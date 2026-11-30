import DependencyInitializer
import DoglyadAIUI
import SwiftUI

@MainActor
final class ApplicationRootViewModel: DStateViewModel<any ApplicationRootStateProtocol> {
    private let createProcess: () -> InitializationProcess
    private let stepSets: [StepSet<InitializationProcess>]
    private var task: Task<Void, Never>?
    private(set) var analytics: AnalyticsManager?

    init(
        createProcess: @escaping () -> InitializationProcess = InitializationProcess.init,
        stepSets: [StepSet<InitializationProcess>]? = nil,
    ) {
        self.createProcess = createProcess
        self.stepSets = stepSets ?? [
            InitializationProcess.stepsTier1,
            InitializationProcess.stepsTier2(),
            InitializationProcess.stepsTier3,
            InitializationProcess.stepsTier4,
            InitializationProcess.stepsTier5,
            InitializationProcess.stepsTier6,
        ]
        super.init(
            state: ApplicationRootInitialState(),
        )
    }

    deinit {
        task?.cancel()
    }

    @MainActor
    func initialize() {
        guard task == nil else {
            return
        }
        switch state {
        case _ as ApplicationRootLoadingState, _ as ApplicationRootSuccessState: return
        default: break
        }
        let previousFailure: ApplicationRootErrorState? = switch state {
        case let state as ApplicationRootErrorState: state
        default: nil
        }
        emit(
            newState: ApplicationRootLoadingState(
                previousFailure: previousFailure,
            ),
        )
        task = Task { [weak self, createProcess, stepSets] in
            let process = createProcess()
            var resultState: (any ApplicationRootStateProtocol)?
            await DependencyInitializer<InitializationProcess, DependencyContainer>(
                createProcess: {
                    process
                },
                stepSets: stepSets,
                onSuccess: { [weak self] result, _ in
                    guard !Task.isCancelled, let self else {
                        return
                    }

                    analytics = result.container.analytics
                    resultState = ApplicationRootSuccessState(
                        container: result.container,
                    )
                },
                onError: { [weak self] error, process, step, _ in
                    guard !Task.isCancelled, let self else {
                        return
                    }

                    InitializationLogger.logFailure(
                        step: step.title,
                        error: error,
                    )
                    analytics = process.analytics
                    resultState = ApplicationRootErrorState(
                        error: error,
                    )
                },
            ).run()
            if Task.isCancelled || !(resultState is ApplicationRootSuccessState) {
                process.connectionManager?.stop()
            }
            self?.task = nil
            guard !Task.isCancelled, let self, let resultState else {
                return
            }
            emit(
                newState: resultState,
            )
        }
    }

    func retryInitialization() {
        initialize()
    }
}
