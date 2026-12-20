import Testing
@testable import KMPNativeLabIOS

@MainActor
struct FixtureRatesTests {
    @Test(.timeLimit(.minutes(1))) func requestMapsSuccessAndMissingRate() async throws {
        let client = FixtureRatesClient()
        defer { client.close() }

        #expect(try await client.loadRate(reverse: false) == 1_085_000)
        await #expect(throws: FixtureRateError.missingRate) {
            try await client.loadRate(reverse: true)
        }
    }

    @Test(.timeLimit(.minutes(1))) func streamDeliversBothValuesAndCompletes() async throws {
        let client = FixtureRatesClient()
        defer { client.close() }

        var updates: [Int64] = []
        try await client.consumeFixtureUpdates { updates.append($0) }
        #expect(updates == [1_085_000, 1_090_000])
    }

    @Test(.timeLimit(.minutes(1))) func cancellingStreamKeepsRepositoryUsable() async throws {
        let (events, recorder) = AsyncStream<FixtureRatesClient.Operation>.makeStream()
        let client = FixtureRatesClient { recorder.yield($0) }
        defer { client.close(); recorder.finish() }

        let collection = Task {
            var updates: [Int64] = []
            do {
                try await client.consumeFixtureUpdates { rate in
                    updates.append(rate)
                    withUnsafeCurrentTask { $0?.cancel() }
                }
                Issue.record("Expected stream cancellation")
            } catch is CancellationError {
                // Expected from the adapter, independent of the Kotlin terminal callback below.
            } catch {
                Issue.record("Unexpected stream error: \(error)")
            }
            return updates
        }
        #expect(await collection.value == [1_085_000])
        var iterator = events.makeAsyncIterator()
        #expect(await iterator.next() == .stream)
        #expect(try await client.loadRate(reverse: false) == 1_085_000)
    }

    @Test(.timeLimit(.minutes(1))) func rapidRefreshCancelsSupersededKotlinRequest() async throws {
        let (events, recorder) = AsyncStream<FixtureRatesClient.Operation>.makeStream()
        defer { recorder.finish() }
        let state = FixtureRatesViewModel { FixtureRatesClient { recorder.yield($0) } }
        defer { state.disappear() }

        state.refresh()
        #expect(state.requestStatus == .loading)
        try await Task.sleep(for: .milliseconds(50))
        state.refresh()
        var iterator = events.makeAsyncIterator()
        #expect(await iterator.next() == .request)
        #expect(state.requestStatus == .loading)

        let deadline = ContinuousClock.now + .seconds(5)
        while state.requestStatus == .loading, ContinuousClock.now < deadline {
            try await Task.sleep(for: .milliseconds(25))
        }
        #expect(state.requestStatus == .success(1_085_000))
    }

    @Test(.timeLimit(.minutes(1))) func screenExitCancelsKotlinWork() async throws {
        let (events, recorder) = AsyncStream<FixtureRatesClient.Operation>.makeStream()
        defer { recorder.finish() }
        let state = FixtureRatesViewModel { FixtureRatesClient { recorder.yield($0) } }
        defer { state.disappear() }

        state.refresh()
        state.startStream()
        let deadline = ContinuousClock.now + .seconds(2)
        while state.updates.isEmpty, ContinuousClock.now < deadline {
            try await Task.sleep(for: .milliseconds(5))
        }
        try #require(state.updates == [1_085_000])
        state.disappear()

        var iterator = events.makeAsyncIterator()
        let terminals = [await iterator.next(), await iterator.next()].compactMap { $0 }
        #expect(terminals.count == 2)
        #expect(terminals.contains(.request))
        #expect(terminals.contains(.stream))
        #expect(state.requestStatus == .idle)
        #expect(!state.isStreaming)
        #expect(state.updates.isEmpty)
    }
}
