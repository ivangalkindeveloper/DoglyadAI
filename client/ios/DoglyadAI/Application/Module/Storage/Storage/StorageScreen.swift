import DoglyadAIUI
import Router
import SwiftUI

struct StorageScreen: View {
    @EnvironmentObject private var container: DependencyContainer
    @EnvironmentObject private var messager: DMessager
    @EnvironmentObject private var router: DRouter
    @EnvironmentObject private var subscriptionViewModel: SubscriptionRootViewModel
    @EnvironmentObject private var ultrasoundViewModel: UltrasoundRootViewModel
    private let arguments: StorageArguments?

    init(
        arguments: StorageArguments?,
    ) {
        self.arguments = arguments
    }

    var body: some View {
        StorageScreenView(
            viewModel: StorageViewModel(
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
                onClinicalDataCleared: { [ultrasoundViewModel] isAll in
                    await ultrasoundViewModel.onClinicalDataCleared(
                        isAll: isAll,
                    )
                },
            ),
        )
    }
}
