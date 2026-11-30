@MainActor
protocol SubscriptionPurchaseContextProtocol: AnyObject {
    func check() async throws -> SubscriptionPurchaseOutcome

    func check(
        transaction: SubscriptionTransactionUpdate,
    ) -> SubscriptionPurchaseOutcome?

    func resume() async throws -> SubscriptionPurchaseOutcome?
}
