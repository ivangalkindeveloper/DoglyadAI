#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct SelectTranscriptParserPreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        private let isLocalAvailable: Bool
        private let state: any SelectTranscriptParserStateProtocol

        init(
            isLocalAvailable: Bool = true,
            state: any SelectTranscriptParserStateProtocol,
        ) {
            self.isLocalAvailable = isLocalAvailable
            self.state = state
        }

        var body: some View {
            let model = SelectTranscriptParserViewModel(
                container: container,
                router: router,
                arguments: SelectTranscriptParserArguments(
                    currentValue: .server,
                    onSelected: { _ in },
                ),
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
                getFoundationModelsAvailability: {
                    isLocalAvailable
                },
            )

            model.preparePreview(
                state: state.copyWith(
                    isFoundationModelsAvailable: isLocalAvailable,
                ),
            )
            return ModuleBottomSheetPreviewView {
                SelectTranscriptParserBottomSheetView(
                    viewModel: model,
                )
            }
            .id(
                ObjectIdentifier(
                    state,
                ),
            )
        }
    }
#endif
