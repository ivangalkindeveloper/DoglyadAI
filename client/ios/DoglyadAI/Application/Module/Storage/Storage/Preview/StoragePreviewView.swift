#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct StoragePreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        @EnvironmentObject private var messager: DMessager
        private let state: any StorageStateProtocol
        private var isSpeechModelAvailable = true

        init(
            state: any StorageStateProtocol,
            isSpeechModelAvailable: Bool = true,
        ) {
            self.state = state
            self.isSpeechModelAvailable = isSpeechModelAvailable
        }

        var body: some View {
            let isErrorPresented = switch state {
            case _ as StorageErrorState: true
            default: false
            }

            let model = StorageViewModel(
                container: container,
                messager: messager,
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
                onClinicalDataCleared: { _ in },
            )

            model.configurePreviewSpeechModel(
                isAvailable: isSpeechModelAvailable,
            )

            model.preparePreview(
                state: state,
            )
            return StorageScreenView(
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
