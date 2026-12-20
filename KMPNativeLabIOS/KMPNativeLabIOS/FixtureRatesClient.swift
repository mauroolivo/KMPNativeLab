import Foundation
import KMPNativeLabShared

nonisolated enum FixtureRateError: LocalizedError, Equatable {
    case missingRate, invalidResponse, unexpectedResult
    case http(Int32), operationFailed(String)

    var errorDescription: String? {
        switch self {
        case .missingRate: "No fixture rate for this currency pair."
        case .invalidResponse: "The fixture response was invalid."
        case .unexpectedResult: "The rate result was unavailable."
        case .http(let code): "The fixture request failed (HTTP \(code))."
        case .operationFailed(let message): message
        }
    }
}

@MainActor
final class FixtureRatesClient {
    nonisolated enum Operation: Sendable { case request, stream }

    private let bridge = RateRepositoryBridge()
    private let onKotlinCancellation: @Sendable (Operation) -> Void

    init(onKotlinCancellation: @escaping @Sendable (Operation) -> Void = { _ in }) {
        self.onKotlinCancellation = onKotlinCancellation
    }

    func loadRate(reverse: Bool) async throws -> Int64 {
        try Task.checkCancellation()
        let slot = RateHandleSlot()
        let onCancellation = onKotlinCancellation
        let rate: Int64 = try await withTaskCancellationHandler {
            try await withCheckedThrowingContinuation { continuation in
                let handle = bridge.startRateRequest(
                    source: reverse ? .usd : .eur, destination: reverse ? .eur : .usd,
                    onTerminal: { @Sendable terminal in
                        slot.finish()
                        if terminal is RateBridgeTerminalCancelled { onCancellation(.request) }
                        continuation.resume(with: Self.requestResult(terminal))
                    }
                )
                slot.install(handle)
            }
        } onCancel: {
            slot.cancel()
        }
        try Task.checkCancellation()
        return rate
    }

    func consumeFixtureUpdates(_ onUpdate: (Int64) -> Void) async throws {
        let slot = RateHandleSlot()
        try await withTaskCancellationHandler {
            try Task.checkCancellation()
            for try await rate in fixtureUpdates(slot: slot) {
                try Task.checkCancellation()
                onUpdate(rate)
            }
            try Task.checkCancellation()
        } onCancel: {
            slot.cancel()
        }
    }

    private func fixtureUpdates(slot: RateHandleSlot) -> AsyncThrowingStream<Int64, Error> {
        let onCancellation = onKotlinCancellation
        let (stream, continuation) = AsyncThrowingStream<Int64, Error>.makeStream()
        continuation.onTermination = { @Sendable termination in
            if case .cancelled = termination { slot.cancel() }
        }
        let handle = bridge.startFixtureUpdates(onUpdate: { @Sendable quote in
            continuation.yield(quote.rateMillionths)
        }, onTerminal: { @Sendable terminal in
            slot.finish()
            switch terminal {
            case is RateBridgeTerminalStreamCompleted:
                continuation.finish()
            case is RateBridgeTerminalCancelled:
                onCancellation(.stream)
                continuation.finish(throwing: CancellationError())
            case let failure as RateBridgeTerminalFailed:
                continuation.finish(throwing: FixtureRateError.operationFailed(failure.message))
            default:
                continuation.finish(throwing: FixtureRateError.unexpectedResult)
            }
        })
        slot.install(handle)
        return stream
    }

    func close() { bridge.close() }

    private nonisolated static func requestResult(_ terminal: any RateBridgeTerminal) -> Result<Int64, Error> {
        switch terminal {
        case is RateBridgeTerminalCancelled:
            return .failure(CancellationError())
        case let failure as RateBridgeTerminalFailed:
            return .failure(FixtureRateError.operationFailed(failure.message))
        case let completion as RateBridgeTerminalRequestCompleted:
            switch completion.result {
            case let success as RateResultSuccess: return .success(success.quote.rateMillionths)
            case is RateResultMissingRate: return .failure(FixtureRateError.missingRate)
            case is RateResultInvalidResponse: return .failure(FixtureRateError.invalidResponse)
            case let failure as RateResultHttpFailure: return .failure(FixtureRateError.http(failure.statusCode))
            default: return .failure(FixtureRateError.unexpectedResult)
            }
        default:
            return .failure(FixtureRateError.unexpectedResult)
        }
    }
}

// Only this slot shares a Kotlin handle across threads. Its Job.cancel() is thread-safe.
// Never call Kotlin under the lock: cancelling can synchronously invoke the terminal callback.
private nonisolated final class RateHandleSlot: @unchecked Sendable {
    private let lock = NSLock()
    private var handle: RateCancellationHandle?
    private var cancelled = false
    private var finished = false

    func install(_ handle: RateCancellationHandle) {
        let shouldCancel = lock.withLock {
            if finished { return false }
            if cancelled { return true }
            self.handle = handle
            return false
        }
        if shouldCancel { handle.cancel() }
    }

    func cancel() {
        let pending = lock.withLock {
            cancelled = true
            let pending = handle
            handle = nil
            return pending
        }
        pending?.cancel()
    }

    func finish() {
        lock.withLock {
            finished = true
            handle = nil
        }
    }
}
