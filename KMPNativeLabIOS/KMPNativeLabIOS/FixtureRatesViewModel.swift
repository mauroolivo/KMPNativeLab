import Foundation
import Observation

@MainActor @Observable
final class FixtureRatesViewModel {
    enum RequestStatus: Equatable {
        case idle, loading, success(Int64), failure(String)
    }

    private(set) var requestStatus: RequestStatus = .idle
    private(set) var updates: [Int64] = []
    private(set) var streamStatus = "Not started"
    private(set) var isStreaming = false
    var reverse = false

    @ObservationIgnored private var client: FixtureRatesClient?
    @ObservationIgnored private var request: Task<Void, Never>?
    @ObservationIgnored private var stream: Task<Void, Never>?
    @ObservationIgnored private let makeClient: @MainActor () -> FixtureRatesClient

    init(makeClient: @escaping @MainActor () -> FixtureRatesClient = { FixtureRatesClient() }) {
        self.makeClient = makeClient
    }

    private func openClient() -> FixtureRatesClient {
        if let client { return client }
        let client = makeClient()
        self.client = client
        return client
    }

    func refresh() {
        request?.cancel()
        requestStatus = .loading
        let client = openClient()
        let reverse = reverse
        request = Task { [weak self] in
            do {
                let rate = try await client.loadRate(reverse: reverse)
                guard !Task.isCancelled else { return }
                self?.requestStatus = .success(rate)
            } catch {
                guard !Task.isCancelled else { return }
                self?.requestStatus = .failure(error.localizedDescription)
            }
        }
    }

    func selectionChanged() {
        request?.cancel()
        request = nil
        requestStatus = .idle
    }

    func startStream() {
        guard !isStreaming else { return }
        let client = openClient()
        updates = []
        isStreaming = true
        streamStatus = "Collecting…"
        stream = Task { [weak self] in
            guard !Task.isCancelled else { return }
            do {
                try await client.consumeFixtureUpdates { rate in
                    self?.updates.append(rate)
                }
                guard !Task.isCancelled else { return }
                self?.streamStatus = "Completed"
            } catch {
                guard !Task.isCancelled else { return }
                self?.streamStatus = error.localizedDescription
            }
            self?.isStreaming = false
        }
    }

    func stopStream() {
        stream?.cancel()
        stream = nil
        isStreaming = false
        streamStatus = "Stopped"
    }

    func disappear() {
        selectionChanged()
        stopStream()
        updates = []
        streamStatus = "Not started"
        client?.close()
        client = nil
    }
}
