@testable import DependencyInitializer
@testable import DoglyadAI
import Foundation
import Testing

@MainActor
struct ApplicationInitializationTests {
    init() {}

    @Test
    func retryRetainsFailureRejectsDuplicatesAndStopsFailedConnection() async throws {
        let probe = Probe()
        let model = makeModel(
            probe: probe,
        )
        model.initialize()
        try await waitUntil {
            probe.continuation != nil
        }
        model.initialize()
        model.retryInitialization()
        #expect(
            probe.starts == 1,
        )
        probe.resume()
        try await waitUntil {
            model.state is ApplicationRootErrorState
        }
        let failure = try #require(
            model.state as? ApplicationRootErrorState,
        )
        #expect(
            probe.stops == 1,
        )

        model.retryInitialization()
        let loading = try #require(
            model.state as? ApplicationRootLoadingState,
        )
        #expect(
            loading.previousFailure === failure,
        )
        try await waitUntil {
            probe.continuation != nil
        }
        model.retryInitialization()
        #expect(
            probe.starts == 2,
        )
        probe.resume()
        try await waitUntil {
            model.state is ApplicationRootErrorState
        }
        #expect(
            probe.stops == 2,
        )
    }

    @Test
    func releasingRootCancelsInitializationAndStopsItsConnection() async throws {
        let probe = Probe()
        var model: ApplicationRootViewModel? = makeModel(
            probe: probe,
        )
        weak var releasedModel = model
        model?.initialize()
        try await waitUntil {
            probe.continuation != nil
        }
        model = nil
        #expect(
            releasedModel == nil,
        )
        probe.resume()
        try await waitUntil {
            probe.stops == 1
        }
        #expect(
            probe.isCancelled,
        )
    }

    private func makeModel(
        probe: Probe,
    ) -> ApplicationRootViewModel {
        ApplicationRootViewModel(
            createProcess: {
                let process = InitializationProcess()
                process.analytics = AnalyticsManager(
                    isEnabled: false,
                )
                process.connectionManager = probe
                return process
            },
            stepSets: [StepSet(
                async: [AsyncInitializationStep<InitializationProcess>(
                    title: "Controlled initialization",
                    run: { _ in
                        await probe.wait()
                        throw InitializationError.noInternetConnection
                    },
                )],
            )],
        )
    }

    private func waitUntil(
        condition: () -> Bool,
    ) async throws {
        let deadline = ContinuousClock.now.advanced(
            by: .seconds(
                5,
            ),
        )
        while !condition(), ContinuousClock.now < deadline {
            try await Task.sleep(
                for: .milliseconds(
                    5,
                ),
            )
        }
        try #require(
            condition(),
        )
    }

    @MainActor
    private final class Probe: ConnectionManagerProtocol {
        private(set) var starts = 0
        private(set) var stops = 0
        private(set) var isCancelled = false
        private(set) var continuation: CheckedContinuation<Void, Never>?

        init() {}

        var isConnected: Bool {
            true
        }

        func start() {}

        func stop() {
            stops += 1
        }

        func wait() async {
            starts += 1
            await withCheckedContinuation {
                continuation = $0
            }
            isCancelled = Task.isCancelled
        }

        func resume() {
            let pending = continuation
            continuation = nil
            pending?.resume()
        }
    }
}
