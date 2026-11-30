#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct MenuPreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        private let state: any MenuStateProtocol
        private var reportsCount: Int? = 12

        init(
            state: any MenuStateProtocol,
            reportsCount: Int? = 12,
        ) {
            self.state = state
            self.reportsCount = reportsCount
        }

        var body: some View {
            let model = MenuViewModel(
                messager: DMessager(),
                container: container,
                router: router,
                getSubscriptionStatus: {
                    ModulePreviewFactory.subscription
                },
                observeSubscriptionStatus: { _ in
                    AnyCancellable {}
                },
                onSubscriptionStatusUpdated: { _ in },
                getSettingsAI: {
                    container.initialSettingsAI
                },
                onRefreshSubscriptionStatus: {},
            )

            model.preparePreview(
                state: state.copyWith(
                    reportsCount: .some(
                        reportsCount,
                    ),
                ),
            )
            return MenuScreenView(
                viewModel: model,
            )
            .id(
                ObjectIdentifier(
                    state,
                ),
            )
        }
    }
#endif
