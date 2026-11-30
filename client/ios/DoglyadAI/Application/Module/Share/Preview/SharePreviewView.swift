#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct SharePreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        @EnvironmentObject private var messager: DMessager
        private let state: any ShareStateProtocol
        private let userEmail: String?
        private let availability: SubscriptionFeatureAvailability

        init(
            state: any ShareStateProtocol,
            userEmail: String? = "doctor@example.com",
            availability: SubscriptionFeatureAvailability = .available,
        ) {
            self.state = state
            self.userEmail = userEmail
            self.availability = availability
        }

        var body: some View {
            let isErrorPresented = switch state {
            case _ as ShareErrorState: true
            default: false
            }

            let model = ShareViewModel(
                container: container,
                messager: messager,
                router: router,
                arguments: ShareArguments(
                    report: ModulePreviewFactory.report,
                ),
                getSubscriptionStatus: {
                    SubscriptionStatus(
                        planId: "pro_monthly",
                        type: .pro,
                        entitlement: SubscriptionEntitlement(
                            requestCountPerDay: 20,
                            formCompletionViaMicrophone: .available,
                            sendingReportByEmail: availability,
                            settingsAI: .available,
                        ),
                        availableCountPerDay: 17,
                    )
                },
                observeSubscriptionStatus: { _ in
                    AnyCancellable {}
                },
                onSubscriptionStatusUpdated: { _ in },
                getSettingsAI: {
                    container.initialSettingsAI
                },
                onRefreshSubscriptionStatus: {},
                getUserEmail: {
                    userEmail
                },
            )

            model.preparePreview(
                state: state,
            )
            return ModuleBottomSheetPreviewView {
                ShareBottomSheetView(
                    viewModel: model,
                )
            }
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
