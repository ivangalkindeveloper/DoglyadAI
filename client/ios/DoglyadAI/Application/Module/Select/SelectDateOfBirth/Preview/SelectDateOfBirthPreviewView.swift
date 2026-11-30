#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct SelectDateOfBirthPreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        private let state: any SelectDateOfBirthStateProtocol

        init(
            state: any SelectDateOfBirthStateProtocol,
        ) {
            self.state = state
        }

        var body: some View {
            let model = SelectDateOfBirthViewModel(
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
                arguments: SelectDateOfBirthArguments(
                    currentValue: Date(
                        timeIntervalSince1970: 631152000,
                    ),
                    onSelected: { _ in },
                ),
            )

            model.preparePreview(
                state: state.copyWith(
                    date: model.state.date,
                ),
            )
            return ModuleBottomSheetPreviewView {
                SelectDateOfBirthBottomSheetView(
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
