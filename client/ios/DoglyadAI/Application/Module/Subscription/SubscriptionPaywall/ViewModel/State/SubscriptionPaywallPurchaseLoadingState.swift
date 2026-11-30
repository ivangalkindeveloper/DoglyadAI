@MainActor
final class SubscriptionPaywallPurchaseLoadingState: SubscriptionPaywallContentState {
    private let plan: SubscriptionPlan

    init(
        content: SubscriptionPaywallContentState,
        plan: SubscriptionPlan,
    ) {
        self.plan = plan
        super.init(
            copying: content,
        )
    }

    override func equals(
        other: SubscriptionPaywallContentState,
    ) -> Bool {
        guard let other = other as? SubscriptionPaywallPurchaseLoadingState else {
            return false
        }
        return super.equals(
            other: other,
        ) && plan == other.plan
    }
}
