#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct SelectTemplatePreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        private let state: any SelectTemplateStateProtocol
        private let templates: [UltrasoundExaminationTemplate]

        init(
            state: any SelectTemplateStateProtocol,
            templates: [UltrasoundExaminationTemplate],
        ) {
            self.state = state
            self.templates = templates
        }

        var body: some View {
            let model = SelectTemplateViewModel(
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
                arguments: SelectTemplateArguments(
                    templates: templates,
                    currentValue: templates.first,
                    onSelected: { _ in },
                ),
            )

            model.preparePreview(
                state: state.copyWith(
                    templates: templates,
                    currentTemplateID: .some(
                        model.state.currentTemplateID,
                    ),
                ),
            )
            return ModuleBottomSheetPreviewView {
                SelectTemplateBottomSheetView(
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
