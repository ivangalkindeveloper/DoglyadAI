import Foundation

struct BillingAppleRequest: Encodable, Sendable {
    private let signedTransaction: String

    init(
        signedTransaction: String,
    ) {
        self.signedTransaction = signedTransaction
    }
}
