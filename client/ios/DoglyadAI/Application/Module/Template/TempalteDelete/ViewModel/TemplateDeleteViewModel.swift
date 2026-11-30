import Combine

@MainActor
final class TemplateDeleteViewModel: DModuleViewModel<any TemplateDeleteStateProtocol> {
    private let arguments: TemplateDeleteArguments?

    init(
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        arguments: TemplateDeleteArguments?,
    ) {
        self.arguments = arguments
        super.init(
            state: TemplateDeleteDefaultState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .bottomSheet(
                .templateDelete,
            ),
        )
    }

    func onTapConfirm() {
        analytics.buttonTapped(
            button: .templateDeleteConfirm,
        )
        coordinator.dismissSheet()
        arguments?.onConfirm()
    }
}
