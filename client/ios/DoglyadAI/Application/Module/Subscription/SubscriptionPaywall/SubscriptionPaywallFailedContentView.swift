import DoglyadAIUI
import SwiftUI

struct SubscriptionPaywallFailedContentView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let state: SubscriptionPaywallOperationErrorState

    init(
        state: SubscriptionPaywallOperationErrorState,
    ) {
        self.state = state
    }

    var body: some View {
        SubscriptionPaywallOffersView(
            state: state,
        )
    }
}
