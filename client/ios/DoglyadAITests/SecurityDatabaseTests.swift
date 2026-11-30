@testable import DoglyadAIDatabase
import Foundation
import Security
import Testing

struct SecurityDatabaseTests {
    init() {}

    @Test
    func billingIdentityDistinguishesMissingDataAndUpdatesExistingRecord() async throws {
        let service = "doglyad.tests.\(UUID())"
        let store = DSecurityDatabase(
            service: service,
        )
        defer {
            SecItemDelete(
                query(
                    service: service,
                ) as CFDictionary,
            )
        }
        #expect(
            try await store.fetchBillingIdentity() == nil,
        )
        let ownerId = UUID()
        try await store.setBillingIdentity(
            value: BillingIdentityDB(
                ownerId: ownerId,
                accessToken: "first-secret",
            ),
        )
        let initial = try #require(
            await store.fetchBillingIdentity(),
        )
        #expect(
            initial.ownerId == ownerId,
        )
        #expect(
            initial.accessToken == "first-secret",
        )
        let restoredOwnerId = UUID()
        try await store.setBillingIdentity(
            value: BillingIdentityDB(
                ownerId: restoredOwnerId,
                accessToken: "restored-secret",
            ),
        )
        let restored = try #require(
            await store.fetchBillingIdentity(),
        )
        #expect(
            restored.ownerId == restoredOwnerId,
        )
        #expect(
            restored.accessToken == "restored-secret",
        )
    }

    @Test
    func corruptedBillingIdentityThrowsAndIsNotSilentlyReplaced() async throws {
        let service = "doglyad.tests.\(UUID())"
        let invalidData = Data(
            "invalid JSON".utf8,
        )
        var insertion = query(
            service: service,
        )
        insertion[
            kSecValueData as String,
        ] = invalidData
        try #require(
            SecItemAdd(
                insertion as CFDictionary,
                nil,
            ) == errSecSuccess,
        )
        defer {
            SecItemDelete(
                query(
                    service: service,
                ) as CFDictionary,
            )
        }
        let store = DSecurityDatabase(
            service: service,
        )
        do {
            _ = try await store.fetchBillingIdentity()
            Issue.record(
                "Corrupted identity must throw instead of registering a new billing owner",
            )
        } catch is DecodingError {} catch {
            Issue.record(
                "Unexpected read error: \(error)",
            )
        }
        var read = query(
            service: service,
        )
        read[
            kSecReturnData as String,
        ] = true
        var result: AnyObject?
        #expect(
            SecItemCopyMatching(
                read as CFDictionary,
                &result,
            ) == errSecSuccess,
        )
        #expect(
            result as? Data == invalidData,
        )
    }

    @Test
    func removingBillingIdentityPreservesOtherKeychainRecordsAndCanBeRepeated() async throws {
        let service = "doglyad.tests.\(UUID())"
        let store = DSecurityDatabase(
            service: service,
        )
        var unrelated = query(
            service: service,
        )
        unrelated[
            kSecAttrAccount as String,
        ] = "unrelated_test_secret"
        unrelated[
            kSecValueData as String,
        ] = Data(
            "preserved".utf8,
        )
        try #require(
            SecItemAdd(
                unrelated as CFDictionary,
                nil,
            ) == errSecSuccess,
        )
        defer {
            var cleanup = query(
                service: service,
            )
            cleanup[
                kSecAttrAccount as String,
            ] = "unrelated_test_secret"
            SecItemDelete(
                cleanup as CFDictionary,
            )
            SecItemDelete(
                query(
                    service: service,
                ) as CFDictionary,
            )
        }
        try await store.setBillingIdentity(
            value: BillingIdentityDB(
                ownerId: UUID(),
                accessToken: "local-test-secret",
            ),
        )
        try await store.removeBillingIdentity()
        try await store.removeBillingIdentity()
        #expect(
            try await store.fetchBillingIdentity() == nil,
        )
        unrelated.removeValue(
            forKey: kSecValueData as String,
        )
        unrelated[
            kSecReturnData as String,
        ] = true
        var result: AnyObject?
        #expect(
            SecItemCopyMatching(
                unrelated as CFDictionary,
                &result,
            ) == errSecSuccess,
        )
        #expect(
            result as? Data == Data(
                "preserved".utf8,
            ),
        )
    }

    @Test
    func clearAllRemovesEveryAccountOnlyWithinItsServiceAndCanBeRepeated() async throws {
        let service = "doglyad.tests.\(UUID())"
        let otherService = "doglyad.tests.\(UUID())"
        let store = DSecurityDatabase(
            service: service,
        )
        let other = DSecurityDatabase(
            service: otherService,
        )
        var scope = query(
            service: service,
        )
        scope.removeValue(
            forKey: kSecAttrAccount as String,
        )
        defer {
            SecItemDelete(
                scope as CFDictionary,
            )
            SecItemDelete(
                query(
                    service: otherService,
                ) as CFDictionary,
            )
        }
        try await store.setBillingIdentity(
            value: BillingIdentityDB(
                ownerId: UUID(),
                accessToken: "fixture",
                recoveryKey: "fixture-key",
            ),
        )
        try await other.setBillingIdentity(
            value: BillingIdentityDB(
                ownerId: UUID(),
                accessToken: "preserved",
            ),
        )
        var extra = scope
        extra[
            kSecAttrAccount as String,
        ] = "another_account"
        extra[
            kSecValueData as String,
        ] = Data(
            "fixture".utf8,
        )
        try #require(
            SecItemAdd(
                extra as CFDictionary,
                nil,
            ) == errSecSuccess,
        )
        try await store.clearAll()
        try await store.clearAll()
        #expect(
            SecItemCopyMatching(
                scope as CFDictionary,
                nil,
            ) == errSecItemNotFound,
        )
        #expect(
            try await store.fetchBillingIdentity() == nil,
        )
        #expect(
            try await other.fetchBillingIdentity()?.accessToken == "preserved",
        )
    }

    @Test
    func pendingPaymentSurvivesStoreRecreationAndRejectsWritesByAnotherOwner() async throws {
        let service = "doglyad.pending.tests.\(UUID())"
        let store = DSecurityDatabase(
            service: service,
        )
        defer {
            Task {
                try await store.clearAll()
            }
        }
        let ownerId = UUID()
        try await store.setBillingIdentity(
            value: BillingIdentityDB(
                ownerId: ownerId,
                accessToken: "fixture",
            ),
        )
        #expect(
            try await store.getPendingPaymentData() == nil,
        )
        try await store.setPendingPaymentData(
            ownerId: ownerId,
            value: "first",
        )
        let recreated = DSecurityDatabase(
            service: service,
        )
        #expect(
            try await recreated.getPendingPaymentData() == "first",
        )
        try await recreated.setBillingIdentity(
            value: BillingIdentityDB(
                ownerId: UUID(),
                accessToken: "new-owner",
            ),
        )
        do {
            try await recreated.setPendingPaymentData(
                ownerId: ownerId,
                value: "stale-write",
            )
            Issue.record(
                "A stale owner must not overwrite a payment",
            )
        } catch is CancellationError {}
        #expect(
            try await recreated.getPendingPaymentData() == "first",
        )
        try await recreated.removeBillingIdentity()
        #expect(
            try await recreated.getPendingPaymentData() == "first",
        )
        try await recreated.clearAll()
        #expect(
            try await recreated.getPendingPaymentData() == nil,
        )
    }

    @Test
    func pendingPaymentRemovalUsesExactValueAndPreservesNewerRecords() async throws {
        let service = "doglyad.pending.tests.\(UUID())"
        let store = DSecurityDatabase(
            service: service,
        )
        defer {
            Task {
                try await store.clearAll()
            }
        }
        let ownerId = UUID()
        try await store.setBillingIdentity(
            value: BillingIdentityDB(
                ownerId: ownerId,
                accessToken: "fixture",
            ),
        )
        #expect(
            try await store.removePendingPaymentData(
                expectedValue: nil,
            ),
        )
        try await store.setPendingPaymentData(
            ownerId: ownerId,
            value: "old",
        )
        let expectedValue = try await store.getPendingPaymentData()
        try await store.setPendingPaymentData(
            ownerId: ownerId,
            value: "new",
        )
        #expect(
            try await !store.removePendingPaymentData(
                expectedValue: expectedValue,
            ),
        )
        #expect(
            try await !store.removePendingPaymentData(
                expectedValue: nil,
            ),
        )
        #expect(
            try await store.getPendingPaymentData() == "new",
        )
        #expect(
            try await store.removePendingPaymentData(
                expectedValue: "new",
            ),
        )
        #expect(
            try await store.removePendingPaymentData(
                expectedValue: nil,
            ),
        )
        #expect(
            try await store.fetchBillingIdentity()?.ownerId == ownerId,
        )
    }

    @Test
    func invalidPendingPaymentEncodingIsNotTreatedAsMissing() async throws {
        let service = "doglyad.pending.tests.\(UUID())"
        let store = DSecurityDatabase(
            service: service,
        )
        var insertion = query(
            service: service,
        )
        insertion[
            kSecAttrAccount as String,
        ] = DKeychainKey.pendingPayment.rawValue
        insertion[
            kSecValueData as String,
        ] = Data(
            [0xFF],
        )
        try #require(
            SecItemAdd(
                insertion as CFDictionary,
                nil,
            ) == errSecSuccess,
        )
        defer {
            Task {
                try await store.clearAll()
            }
        }
        do {
            _ = try await store.getPendingPaymentData()
            Issue.record(
                "Invalid UTF-8 must propagate a read failure",
            )
        } catch DSecurityDatabaseError.unhandled(
            status: errSecDecode,
        ) {}
        do {
            _ = try await store.removePendingPaymentData(
                expectedValue: nil,
            )
            Issue.record(
                "Invalid data must not be removed as absent",
            )
        } catch DSecurityDatabaseError.unhandled(
            status: errSecDecode,
        ) {}
    }

    private func query(
        service: String,
    ) -> [String: Any] {
        [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: DKeychainKey.billingIdentity.rawValue,
        ]
    }
}
