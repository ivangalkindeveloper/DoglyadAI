import DoglyadAIUI
import SwiftUI

struct PhotoViewScreen: View {
    @EnvironmentObject private var messager: DMessager
    @EnvironmentObject private var container: DependencyContainer
    @EnvironmentObject private var router: DRouter
    @EnvironmentObject private var subscription: SubscriptionRootViewModel
    private let arguments: PhotoViewArguments

    init(
        arguments: PhotoViewArguments,
    ) {
        self.arguments = arguments
    }

    var body: some View {
        PhotoViewScreenView(
            viewModel: PhotoViewViewModel(
                container: container,
                messager: messager,
                router: router,
                getSubscriptionStatus: { [subscription] in
                    subscription.status
                },
                observeSubscriptionStatus: { [subscription] observer in
                    subscription.observeStatus(
                        observer: observer,
                    )
                },
                onSubscriptionStatusUpdated: { [subscription] status in
                    subscription.update(
                        status: status,
                    )
                },
                getSettingsAI: { [subscription] in
                    subscription.resolveSettingsAI()
                },
                onRefreshSubscriptionStatus: { [subscription] in
                    await subscription.refreshStatus()
                },
                arguments: arguments,
            ),
        )
    }
}
