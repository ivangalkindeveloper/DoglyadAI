struct BillingAutoRenewalRequest: Encodable, Sendable {
    private let isAutoRenewing: Bool

    init(
        isAutoRenewing: Bool,
    ) {
        self.isAutoRenewing = isAutoRenewing
    }
}
