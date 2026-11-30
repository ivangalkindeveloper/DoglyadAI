import Foundation

public protocol DSecurityDatabaseProtocol: DDatabaseClearProtocol, Sendable {
    func fetchBillingIdentity() async throws -> BillingIdentityDB?

    func setBillingIdentity(
        value: BillingIdentityDB,
    ) async throws

    func removeBillingIdentity() async throws

    func setBillingRecoveryKey(
        ownerId: UUID,
        value: String,
    ) async throws

    func getPendingPaymentData() async throws -> String?

    func setPendingPaymentData(
        ownerId: UUID,
        value: String,
    ) async throws

    func removePendingPaymentData(
        expectedValue: String?,
    ) async throws -> Bool
}
