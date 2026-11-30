import DoglyadAIDatabase
import Foundation

@MainActor
final class PendingPaymentTestSecurityDatabase: DSecurityDatabaseProtocol {
    var identity: BillingIdentityDB?
    var data: String?
    var isReadFailed = false
    var isWriteFailed = false
    var isRemovalFailed = false
    var onRead: (() async throws -> Void)?
    var onRemove: (() async throws -> Void)?
    private(set) var readCount = 0

    init(
        identity: BillingIdentityDB? = nil,
        data: String? = nil,
    ) {
        self.identity = identity
        self.data = data
    }

    func clearAll() async throws {
        identity = nil
        data = nil
    }

    func fetchBillingIdentity() async throws -> BillingIdentityDB? {
        identity
    }

    func setBillingIdentity(
        value: BillingIdentityDB,
    ) async throws {
        identity = value
    }

    func removeBillingIdentity() async throws {
        identity = nil
    }

    func setBillingRecoveryKey(
        ownerId: UUID,
        value: String,
    ) async throws {
        guard let identity, identity.ownerId == ownerId else {
            throw CancellationError()
        }
        self.identity = BillingIdentityDB(
            ownerId: ownerId,
            accessToken: identity.accessToken,
            recoveryKey: value,
        )
    }

    func getPendingPaymentData() async throws -> String? {
        readCount += 1
        try await onRead?()
        if isReadFailed {
            throw CocoaError(
                .fileReadUnknown,
            )
        }
        return data
    }

    func setPendingPaymentData(
        ownerId: UUID,
        value: String,
    ) async throws {
        if isWriteFailed {
            throw CocoaError(
                .fileWriteUnknown,
            )
        }
        guard identity?.ownerId == ownerId else {
            throw CancellationError()
        }
        data = value
    }

    func removePendingPaymentData(
        expectedValue: String?,
    ) async throws -> Bool {
        try await onRemove?()
        if isRemovalFailed {
            throw CocoaError(
                .fileWriteUnknown,
            )
        }
        guard data == expectedValue else {
            return false
        }
        data = nil
        return true
    }
}
