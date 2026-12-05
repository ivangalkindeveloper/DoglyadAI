import Combine

@MainActor
final class StorageClearAllViewModel: DModuleViewModel<any StorageClearAllStateProtocol> {
    private let arguments: StorageClearAllArguments?

    init(
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        arguments: StorageClearAllArguments?,
    ) {
        self.arguments = arguments
        super.init(
            state: StorageClearAllDefaultState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .bottomSheet(
                .storageClearAll,
            ),
        )
    }

    var descriptionKey: L10NKey {
        isFullAccess ? .storageClearAllFullAccessWarningDescription : .storageClearAllWarningDescription
    }

    func onTapConfirm() {
        analytics.buttonTapped(
            button: .storageClearAllConfirm,
        )
        coordinator.dismissSheet()
        arguments?.onConfirm()
    }
}
