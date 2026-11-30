#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct ScanPreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        @EnvironmentObject private var messager: DMessager
        private let state: any ScanStateProtocol
        private var isDraftPresent = true
        private var isPatientPreparedForExamination = true

        init(
            state: any ScanStateProtocol,
            isDraftPresent: Bool = true,
            isPatientPreparedForExamination: Bool = true,
        ) {
            self.state = state
            self.isDraftPresent = isDraftPresent
            self.isPatientPreparedForExamination = isPatientPreparedForExamination
        }

        var body: some View {
            let isErrorPresented = switch state {
            case _ as ScanInitializationErrorState, _ as ScanErrorState: true
            default: false
            }

            let model = ScanViewModel(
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
                observeExaminationChanges: { _ in
                    AnyCancellable {}
                },
                getSelectedTemplate: {
                    ModulePreviewFactory.template
                },
                onTemplateSelected: { _ in },
                onTemplateReset: {},
                getNeuralModel: {
                    container.ultrasoundExaminationNeuralModelDefault
                },
                onNeuralModelSelected: { _ in },
                onStartReportGeneration: { _ in
                    ModulePreviewFactory.report
                },
            )

            if isDraftPresent {
                model.patientNameTextController.setText(
                    proposedValue: "Тестовый пациент",
                )

                model.examinationDescriptionTextController.setText(
                    proposedValue: UltrasoundExaminationReportPreviewFactory.description,
                )

                model.photos = ModulePreviewFactory.photos
            }

            model.isPatientPreparedForExamination = isPatientPreparedForExamination

            model.preparePreview(
                state: state,
            )
            return ScanScreenView(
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
