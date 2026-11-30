#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct ReadyMadeTemplateListPreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        private let state: any ReadyMadeTemplateListStateProtocol

        init(
            state: any ReadyMadeTemplateListStateProtocol,
        ) {
            self.state = state
        }

        var body: some View {
            let isErrorPresented = switch state {
            case _ as ReadyMadeTemplateListErrorState: true
            default: false
            }

            let model = ReadyMadeTemplateListViewModel(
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
                arguments: ReadyMadeTemplateListArguments(
                    onTemplateSelected: { _ in },
                ),
            )

            model.preparePreview(
                state: state,
            )
            return ReadyMadeTemplateListScreenView(
                viewModel: model,
            )
            .previewError(
                isPresented: isErrorPresented,
            )
            .id(
                ObjectIdentifier(
                    state,
                ),
            )
        }
    }
#endif
