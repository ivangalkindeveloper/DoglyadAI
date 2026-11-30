#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct WorkSettingsPreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        @EnvironmentObject private var messager: DMessager
        private let state: any WorkSettingsStateProtocol
        private var isNeedPatientConsent: Bool = true

        init(
            state: any WorkSettingsStateProtocol,
            isNeedPatientConsent: Bool = true,
        ) {
            self.state = state
            self.isNeedPatientConsent = isNeedPatientConsent
        }

        var body: some View {
            let isErrorPresented = switch state {
            case _ as WorkSettingsErrorState: true
            default: false
            }

            let model = WorkSettingsViewModel(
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
                getInitialEmail: {
                    "doctor@example.com"
                },
                getInitialIsNeedPatientConsent: {
                    isNeedPatientConsent
                },
                getInitialIsRecommendationsIncluded: {
                    true
                },
                getInitialIsPhotoRemarks: {
                    true
                },
                getInitialIsDescriptionRemarks: {
                    true
                },
                onSaved: { _, _, _, _, _ in },
            )

            model.preparePreview(
                state: state,
            )
            return WorkSettingsScreenView(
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
