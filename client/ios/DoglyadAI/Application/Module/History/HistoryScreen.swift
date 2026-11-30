import DoglyadAIUI
import Router
import SwiftUI

struct HistoryScreen: View {
    @EnvironmentObject private var messager: DMessager
    @EnvironmentObject private var container: DependencyContainer
    @EnvironmentObject private var router: DRouter
    @EnvironmentObject private var subscriptionViewModel: SubscriptionRootViewModel
    @EnvironmentObject private var ultrasoundViewModel: UltrasoundRootViewModel
    private let arguments: HistoryArguments?

    init(
        arguments: HistoryArguments?,
    ) {
        self.arguments = arguments
    }

    var body: some View {
        HistoryScreenView(
            viewModel: HistoryViewModel(
                messager: messager,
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
                currentReport: { [ultrasoundViewModel] in
                    ultrasoundViewModel.reportGenerations.current(
                        report: $0,
                    )
                },
                observeReports: { [ultrasoundViewModel] in
                    ultrasoundViewModel.reportGenerations.observe(
                        observer: $0,
                    )
                },
            ),
        )
    }
}
