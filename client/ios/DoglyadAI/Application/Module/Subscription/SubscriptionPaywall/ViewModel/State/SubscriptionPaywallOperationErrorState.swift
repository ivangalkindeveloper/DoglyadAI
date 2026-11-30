@MainActor
final class SubscriptionPaywallOperationErrorState: SubscriptionPaywallContentState {
    let errorDescription: String
    let previousState: SubscriptionPaywallContentState

    init(
        errorDescription: String,
        previousState: SubscriptionPaywallContentState,
    ) {
        self.errorDescription = errorDescription
        self.previousState = previousState
        super.init(
            copying: previousState,
        )
    }

    override func equals(
        other: SubscriptionPaywallContentState,
    ) -> Bool {
        guard let other = other as? SubscriptionPaywallOperationErrorState else {
            return false
        }
        return super.equals(
            other: other,
        ) && errorDescription == other.errorDescription && previousState == other.previousState
    }
}
