import DoglyadAIUI
import Router
import SwiftUI

struct TemplateEditScreen: View {
    @EnvironmentObject private var container: DependencyContainer
    @EnvironmentObject private var messager: DMessager
    @EnvironmentObject private var router: DRouter
    @EnvironmentObject private var ultrasoundViewModel: UltrasoundRootViewModel
    @EnvironmentObject private var subscriptionViewModel: SubscriptionRootViewModel
    private let arguments: TemplateEditArguments

    init(
        arguments: TemplateEditArguments,
    ) {
        self.arguments = arguments
    }

    var body: some View {
        TemplateEditScreenView(
            viewModel: TemplateEditViewModel(
                container: container,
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
                messager: messager,
                arguments: arguments,
                onSaveTemplate: { [ultrasoundViewModel, arguments] template in
                    try await ultrasoundViewModel.saveTemplate(
                        template: template,
                        onChanged: {
                            arguments.onTemplatesChanged?()
                        },
                    )
                },
                onDeleteTemplate: { [ultrasoundViewModel, arguments] id in
                    try await ultrasoundViewModel.deleteTemplate(
                        id: id,
                        onChanged: {
                            arguments.onTemplatesChanged?()
                        },
                    )
                },
            ),
        )
    }
}
