import Foundation

struct BillingRecoveryRequest: Encodable, Sendable {
    private let recoveryKey: String

    init(
        recoveryKey: String,
    ) {
        self.recoveryKey = recoveryKey
    }
}
