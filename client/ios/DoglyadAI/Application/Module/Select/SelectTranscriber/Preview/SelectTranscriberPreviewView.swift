#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct SelectTranscriberPreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        private let systemTranscriber: TranscriberType
        private let isLocalAvailable: Bool
        private let state: any SelectTranscriberStateProtocol

        init(
            systemTranscriber: TranscriberType = .speechAnalyzer,
            isLocalAvailable: Bool = true,
            state: any SelectTranscriberStateProtocol,
        ) {
            self.systemTranscriber = systemTranscriber
            self.isLocalAvailable = isLocalAvailable
            self.state = state
        }

        var body: some View {
            let model = SelectTranscriberViewModel(
                container: container,
                router: router,
                arguments: SelectTranscriberArguments(
                    currentValue: systemTranscriber,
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
            )

            model.preparePreview(
                state: state.copyWith(
                    options: isLocalAvailable ? [systemTranscriber, .whisperKit, .tOne] : [.whisperKit, .tOne],
                ),
            )
            return ModuleBottomSheetPreviewView {
                SelectTranscriberBottomSheetView(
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
