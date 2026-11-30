import Foundation

struct BillingPendingPayment: Codable {
    let ownerId: UUID
    let paymentId: UUID
    let plan: SubscriptionPlan

    init(
        ownerId: UUID,
        paymentId: UUID,
        plan: SubscriptionPlan,
    ) {
        self.ownerId = ownerId
        self.paymentId = paymentId
        self.plan = plan
    }
}
