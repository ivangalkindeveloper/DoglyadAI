import Foundation

struct BillingPreparePaymentRequest: Encodable, Sendable {
    private let planId: String
    private let price: BillingPrice
    private let isAutoRenewing: Bool
    private let legalDate: Date

    init(
        planId: String,
        price: BillingPrice,
        isAutoRenewing: Bool,
        legalDate: Date,
    ) {
        self.planId = planId
        self.price = price
        self.isAutoRenewing = isAutoRenewing
        self.legalDate = legalDate
    }
}
