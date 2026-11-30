#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct ReportDetailPreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        @EnvironmentObject private var messager: DMessager
        private let state: any ReportDetailStateProtocol

        init(
            state: any ReportDetailStateProtocol,
        ) {
            self.state = state
        }

        var body: some View {
            let isErrorPresented = switch state {
            case _ as ReportDetailErrorState: true
            default: false
            }

            let model = ReportDetailViewModel(
                container: container,
                messager: messager,
                router: router,
                initialReport: ModulePreviewFactory.report,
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
                getNeuralModel: {
                    container.ultrasoundExaminationNeuralModelDefault
                },
                onNeuralModelSelected: { _ in },
                currentReport: {
                    $0
                },
                observeReports: { _ in
                    AnyCancellable {}
                },
                onStartReportGeneration: { _, _ in
                    ModulePreviewFactory.report
                },
            )

            model.preparePreview(
                state: state,
            )
            return ReportDetailScreenView(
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

    struct ReportDetailExpandableTextPreviewView: DViewProtocol {
        @EnvironmentObject var theme: DTheme
        private let fixture: ExpandableContentPreviewFixture
        private let scenario: ExpandableContentPreviewFixture.Scenario

        init(
            scenario: ExpandableContentPreviewFixture.Scenario,
        ) {
            fixture = ExpandableContentPreviewFixture(
                scenario: scenario,
            )
            self.scenario = scenario
        }

        var body: some View {
            ReportDetailExpandableTextView(
                text: fixture.text,
                backgroundColor: color.grayscaleBackgroundWeak,
                collapsedLineLimit: fixture.collapsedLineLimit,
            )
            .id(
                scenario,
            )
            .padding(
                size.s16,
            )
            .frame(
                width: fixture.width,
                alignment: .leading,
            )
            .background {
                DCardBackground(
                    cornerRadius: size.cardCornerRadius,
                    color: color.grayscaleBackgroundWeak,
                )
            }
            .padding(
                size.s16,
            )
        }
    }
#endif
