import Foundation

struct BillingCheckPaymentRequest: Encodable, Sendable {
    private let paymentId: UUID
    private let isAbandoned: Bool

    init(
        paymentId: UUID,
        isAbandoned: Bool,
    ) {
        self.paymentId = paymentId
        self.isAbandoned = isAbandoned
    }
}
