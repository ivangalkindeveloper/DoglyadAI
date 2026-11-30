import Combine
import DoglyadAIUI
import Foundation
import NestedObservableObject

@MainActor
final class SubscriptionRecoveryViewModel: DModuleViewModel<any SubscriptionRecoveryStateProtocol> {
    private let messager: DMessager
    @Published var focus: SubscriptionRecoveryFocus?
    @NestedObservableObject var recoveryTextController = DTextFieldController()
    private let arguments: SubscriptionRecoveryArguments?
    private let recover: (String) async throws -> SubscriptionStatus?

    init(
        messager: DMessager,
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        arguments: SubscriptionRecoveryArguments?,
        recover: @escaping (String) async throws -> SubscriptionStatus?,
    ) {
        self.messager = messager
        self.arguments = arguments
        self.recover = recover
        super.init(
            state: SubscriptionRecoveryInitialState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .subscriptionRecovery,
            ),
        )
    }

    var isProcessing: Bool {
        switch state {
        case _ as SubscriptionRecoveryRestoreLoadingState: true
        default: false
        }
    }

    override func onDisappear() {
        super.onDisappear()
        emit(
            newState: SubscriptionRecoveryInitialState(),
        )
    }

    func onTapBack() {
        guard !router.path.isEmpty else {
            return
        }
        cancelOperationTask()
        coordinator.pop()
    }

    func onFocusChanged(
        focus: SubscriptionRecoveryFocus?,
    ) {
        self.focus = focus
    }

    func unfocus() {
        focus = nil
    }

    func onTapRestore() {
        guard !isProcessing else {
            return
        }
        unfocus()
        let key = recoveryTextController.text.trimmingCharacters(
            in: .whitespacesAndNewlines,
        )
        let loading = SubscriptionRecoveryRestoreLoadingState()
        emit(
            newState: loading,
        )
        operationTask = Task {
            guard !Task.isCancelled, state === loading else {
                return
            }
            do {
                let status = try await recover(
                    key,
                )
                guard !Task.isCancelled, state === loading else {
                    return
                }
                updateSubscriptionStatus(
                    status: status,
                )
                guard status != nil else {
                    emit(
                        newState: SubscriptionRecoveryInitialState(),
                    )
                    messager.show(
                        type: .error,
                        title: l10n[
                            .subscriptionRecoveryNoActiveTitle,
                        ],
                        description: l10n[
                            .subscriptionRecoveryNoActiveDescription,
                        ],
                    )
                    return
                }
                messager.show(
                    type: .success,
                    title: l10n[
                        .subscriptionRecoverySuccessTitle,
                    ],
                    description: l10n[
                        .subscriptionRecoverySuccessDescription,
                    ],
                )
                coordinator.pop()
                arguments?.onRecovered?()
            } catch {
                guard !Task.isCancelled, state === loading else {
                    return
                }
                emit(
                    newState: SubscriptionRecoveryInitialState(),
                )
                messager.showUnknownError(
                    l10n: l10n,
                )
            }
        }
    }
}
