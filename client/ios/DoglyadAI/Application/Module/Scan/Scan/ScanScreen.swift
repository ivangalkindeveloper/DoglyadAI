import DoglyadAIUI
import Router
import SwiftUI

struct ScanScreen: View {
    @EnvironmentObject private var container: DependencyContainer
    @EnvironmentObject private var messager: DMessager
    @EnvironmentObject private var router: DRouter
    @EnvironmentObject private var ultrasoundViewModel: UltrasoundRootViewModel
    @EnvironmentObject private var subscriptionViewModel: SubscriptionRootViewModel
    private let arguments: ScanArguments?

    init(
        arguments: ScanArguments?,
    ) {
        self.arguments = arguments
    }

    var body: some View {
        ScanScreenView(
            viewModel: ScanViewModel(
                container: container,
                messager: messager,
                router: router,
                getSubscriptionStatus: { [subscriptionViewModel] in
                    subscriptionViewModel.status
                },
                observeSubscriptionStatus: { [subscriptionViewModel] observer in
                    subscriptionViewModel.observeStatus(
                        observer: observer,
                    )
                },
                onSubscriptionStatusUpdated: { [subscriptionViewModel] status in
                    subscriptionViewModel.update(
                        status: status,
                    )
                },
                getSettingsAI: { [subscriptionViewModel] in
                    subscriptionViewModel.resolveSettingsAI()
                },
                onRefreshSubscriptionStatus: { [subscriptionViewModel] in
                    await subscriptionViewModel.refreshStatus()
                },
                observeExaminationChanges: { [ultrasoundViewModel] observer in
                    ultrasoundViewModel.observeChanges(
                        observer: observer,
                    )
                },
                getSelectedTemplate: { [ultrasoundViewModel] in
                    ultrasoundViewModel.template
                },
                onTemplateSelected: { [ultrasoundViewModel] template in
                    try await ultrasoundViewModel.selectTemplate(
                        template: template,
                    )
                },
                onTemplateReset: { [ultrasoundViewModel] in
                    try await ultrasoundViewModel.resetTemplate()
                },
                getNeuralModel: { [ultrasoundViewModel] in
                    ultrasoundViewModel.neuralModel
                },
                onNeuralModelSelected: { [ultrasoundViewModel] model in
                    try await ultrasoundViewModel.saveNeuralModel(
                        model: model,
                    )
                },
                onStartReportGeneration: { [ultrasoundViewModel] request in
                    try await ultrasoundViewModel.reportGenerations.start(
                        request: request,
                        replacing: nil,
                    )
                },
            ),
        )
    }
}
