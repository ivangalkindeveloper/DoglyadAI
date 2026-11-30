import Combine
import Router

@MainActor
final class RequestLimitExceededViewModel: DModuleViewModel<any RequestLimitExceededStateProtocol> {
    init(
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
    ) {
        super.init(
            state: RequestLimitExceededDefaultState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .bottomSheet(
                .requestLimitExceeded,
            ),
        )
    }

    func onTapUpgrade() {
        analytics.buttonTapped(
            button: .requestLimitUpgrade,
        )
        coordinator.showSubscriptionPaywall(
            isSheetDismissalRequired: true,
        )
    }
}
