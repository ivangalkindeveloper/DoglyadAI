import DoglyadAIDatabase
import Foundation

actor LocalResetTestSecurityDatabase: DSecurityDatabaseProtocol {
    private var isClearFailed: Bool
    private(set) var clearCount = 0
    private(set) var removalCount = 0

    init(
        isClearFailed: Bool = false,
    ) {
        self.isClearFailed = isClearFailed
    }

    func clearAll() async throws {
        clearCount += 1
        if isClearFailed {
            throw CocoaError(
                .fileWriteUnknown,
            )
        }
    }

    func fetchBillingIdentity() async throws -> BillingIdentityDB? {
        nil
    }

    func setBillingIdentity(
        value _: BillingIdentityDB,
    ) async throws {}

    func removeBillingIdentity() async throws {
        removalCount += 1
    }

    func setBillingRecoveryKey(
        ownerId _: UUID,
        value _: String,
    ) async throws {}

    func getPendingPaymentData() async throws -> String? {
        nil
    }

    func setPendingPaymentData(
        ownerId _: UUID,
        value _: String,
    ) async throws {
        throw CocoaError(
            .featureUnsupported,
        )
    }

    func removePendingPaymentData(
        expectedValue: String?,
    ) async throws -> Bool {
        expectedValue == nil
    }

    func setIsClearFailed(
        value: Bool,
    ) {
        isClearFailed = value
    }
}
