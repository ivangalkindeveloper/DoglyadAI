@testable import DoglyadAI
import DoglyadAIDatabase
import Foundation
import Testing

@MainActor
struct PendingPaymentRestorationTests {
    private let plan: SubscriptionPlan

    init() {
        plan = SubscriptionPlan(
            id: "monthly",
            source: .robokassa,
            type: .pro,
            period: .monthly,
            title: "Pro monthly",
            price: "100 ₽",
            billingPrice: BillingPrice(
                amountMinor: 10000,
                oldAmountMinor: 13000,
                currencyIso2Code: "RUB",
            ),
        )
    }

    @Test
    func purchaseIsPersistedBeforeCallbackAndBrowserAndRestoredByANewRoot() async throws {
        let backend = SubscriptionTestBackendRepository()
        let storage = PendingPaymentTestSecurityDatabase(
            identity: BillingIdentityDB(
                ownerId: backend.ownerID,
                accessToken: "fixture",
            ),
        )
        let paymentID = UUID()
        backend.onPreparePayment = {
            BillingPreparePaymentResponse(
                payment: payment(
                    id: paymentID,
                    state: .created,
                ),
                checkoutUrl: "https://auth.robokassa.ru/merchant/Invoice/test",
            )
        }
        backend.payments[
            paymentID,
        ] = payment(
            id: paymentID,
            state: .pending,
        )
        var isPrepared = false
        var browserCount = 0
        let provider = SubscriptionRobokassaRepository(
            backend: backend,
            securityDatabase: storage,
            openCheckout: { _ in
                #expect(
                    isPrepared,
                )
                let saved = try decode(
                    data: #require(
                        storage.data,
                    ),
                )
                #expect(
                    saved.ownerId == backend.ownerID && saved.paymentId == paymentID && saved.plan == plan,
                )
                browserCount += 1
                return false
            },
        )
        let outcome = try await provider.purchase(
            plan: plan,
            isAutoRenewing: true,
            onPurchasePrepared: { _ in
                #expect(
                    storage.data != nil,
                )
                isPrepared = true
            },
        )
        guard case .pending = outcome else {
            Issue.record(
                "Unconfirmed checkout must stay pending",
            )
            return
        }
        let root = makeRoot(
            backend: backend,
            storage: storage,
            provider: provider,
        )
        guard case .pending = try await root.purchase(
            plan: plan,
        ) else {
            Issue.record(
                "A restored checkout must be resumed",
            )
            return
        }
        #expect(
            backend.prepareCount == 1 && browserCount == 1,
        )
        backend.payments[
            paymentID,
        ] = payment(
            id: paymentID,
            state: .succeeded,
        )
        backend.isAccessAvailable = true
        guard case .completed = try await root.checkPurchase() else {
            Issue.record(
                "Matching payment and access must complete checkout",
            )
            return
        }
        #expect(
            backend.checkedPayments == [paymentID, paymentID, paymentID],
        )
        #expect(
            storage.data == nil,
        )
    }

    @Test
    func recreatedKeychainAndRootRestoreExactPaymentWithoutPreparingAnOrder() async throws {
        let backend = SubscriptionTestBackendRepository()
        let service = "PendingPaymentRestorationTests." + UUID().uuidString
        let store = DSecurityDatabase(
            service: service,
        )
        defer {
            Task {
                try await store.clearAll()
            }
        }
        try await store.setBillingIdentity(
            value: BillingIdentityDB(
                ownerId: backend.ownerID,
                accessToken: "fixture",
            ),
        )
        let id = UUID()
        let data = try encode(
            pending: BillingPendingPayment(
                ownerId: backend.ownerID,
                paymentId: id,
                plan: plan,
            ),
        )
        try await store.setPendingPaymentData(
            ownerId: backend.ownerID,
            value: data,
        )
        backend.payments[
            id,
        ] = payment(
            id: id,
            state: .succeeded,
        )
        backend.isAccessAvailable = true
        let restoredStore = DSecurityDatabase(
            service: service,
        )
        let root = makeRoot(
            backend: backend,
            storage: restoredStore,
        )
        guard case let .completed(
            status,
        ) = try await root.checkPurchase() else {
            Issue.record(
                "A new root must restore persisted payment verification",
            )
            return
        }
        #expect(
            status == backend.status,
        )
        #expect(
            backend.checkedPayments == [id],
        )
        #expect(
            backend.prepareCount == 0,
        )
        #expect(
            try await restoredStore.getPendingPaymentData() == nil,
        )
    }

    @Test(
        arguments: [false, true],
    )
    func storageFailureOrOwnerChangePreventsBrowserLaunch(
        isOwnerChanged: Bool,
    ) async throws {
        let backend = SubscriptionTestBackendRepository()
        let storage = PendingPaymentTestSecurityDatabase(
            identity: BillingIdentityDB(
                ownerId: backend.ownerID,
                accessToken: "fixture",
            ),
            data: "previous",
        )
        storage.isWriteFailed = !isOwnerChanged
        backend.onPreparePayment = {
            if isOwnerChanged {
                storage.identity = BillingIdentityDB(
                    ownerId: UUID(),
                    accessToken: "replacement",
                )
            }
            return BillingPreparePaymentResponse(
                payment: payment(
                    id: UUID(),
                    state: .created,
                ),
                checkoutUrl: "https://auth.robokassa.ru/merchant/Invoice/test",
            )
        }
        var isPrepared = false
        var isOpened = false
        let provider = SubscriptionRobokassaRepository(
            backend: backend,
            securityDatabase: storage,
            openCheckout: { _ in
                isOpened = true
                return true
            },
        )
        do {
            _ = try await provider.purchase(
                plan: plan,
                isAutoRenewing: true,
                onPurchasePrepared: { _ in
                    isPrepared = true
                },
            )
            Issue.record(
                "Checkout cannot open before durable owner-bound persistence",
            )
        } catch is CancellationError {
            #expect(
                isOwnerChanged,
            )
        } catch let error as CocoaError {
            #expect(
                !isOwnerChanged && error.code == .fileWriteUnknown,
            )
        }
        #expect(
            !isOpened && !isPrepared,
        )
        #expect(
            storage.data == "previous",
        )
    }

    @Test(
        arguments: [BillingPaymentState.created, .pending, .needsReview],
    )
    func existingAccessDoesNotCompleteRestoredUnconfirmedPayment(
        state: BillingPaymentState,
    ) async throws {
        let backend = SubscriptionTestBackendRepository()
        let storage = PendingPaymentTestSecurityDatabase()
        let id = try seed(
            backend: backend,
            storage: storage,
        )
        backend.payments[
            id,
        ] = payment(
            id: id,
            state: state,
        )
        backend.isAccessAvailable = true
        let root = makeRoot(
            backend: backend,
            storage: storage,
        )
        guard case .pending = try await root.checkPurchase() else {
            Issue.record(
                "Existing access is not payment evidence",
            )
            return
        }
        #expect(
            storage.data != nil,
        )
        #expect(
            backend.statusRequestCount == 0 && backend.prepareCount == 0,
        )
    }

    @Test
    func confirmedPaymentRetainsRecordUntilAccessRefreshSucceedsWithoutRecheckingPayment() async throws {
        let backend = SubscriptionTestBackendRepository()
        let storage = PendingPaymentTestSecurityDatabase()
        let id = try seed(
            backend: backend,
            storage: storage,
        )
        backend.payments[
            id,
        ] = payment(
            id: id,
            state: .succeeded,
        )
        let root = makeRoot(
            backend: backend,
            storage: storage,
        )
        backend.onFetchStatus = {
            throw URLError(
                .notConnectedToInternet,
            )
        }
        do {
            _ = try await root.checkPurchase()
            Issue.record(
                "Access refresh must propagate failure",
            )
        } catch is URLError {}
        #expect(
            storage.data != nil,
        )
        backend.onFetchStatus = nil
        guard case .pending = try await root.checkPurchase() else {
            Issue.record(
                "Confirmed payment without access stays retryable",
            )
            return
        }
        #expect(
            storage.data != nil,
        )
        backend.isAccessAvailable = true
        guard case .completed = try await root.checkPurchase() else {
            Issue.record(
                "Access must complete the verified purchase",
            )
            return
        }
        #expect(
            backend.checkedPayments == [id],
        )
        #expect(
            storage.data == nil,
        )
    }

    @Test(
        arguments: [BillingPaymentState.canceled, .refunded],
    )
    func terminalRestoredPaymentClearsItsRecord(
        state: BillingPaymentState,
    ) async throws {
        let backend = SubscriptionTestBackendRepository()
        let storage = PendingPaymentTestSecurityDatabase()
        let id = try seed(
            backend: backend,
            storage: storage,
        )
        backend.payments[
            id,
        ] = payment(
            id: id,
            state: state,
        )
        let root = makeRoot(
            backend: backend,
            storage: storage,
        )
        guard case .cancelled = try await root.checkPurchase() else {
            Issue.record(
                "Terminal payment must release checkout",
            )
            return
        }
        #expect(
            storage.data == nil && backend.statusRequestCount == 0,
        )
    }

    @Test
    func anotherOwnersPaymentIsDiscardedWithoutVerification() async throws {
        let backend = SubscriptionTestBackendRepository()
        let storage = PendingPaymentTestSecurityDatabase()
        _ = try seed(
            backend: backend,
            storage: storage,
        )
        backend.ownerID = UUID()
        let root = makeRoot(
            backend: backend,
            storage: storage,
        )
        guard case .pending = try await root.checkPurchase() else {
            Issue.record(
                "Another owner's payment cannot complete checkout",
            )
            return
        }
        #expect(
            storage.data == nil && backend.checkedPayments.isEmpty && backend.prepareCount == 0,
        )
    }

    @Test(
        arguments: [false, true],
    )
    func restoredPaymentRejectsDifferentPaymentOrPlan(
        isDifferentPlan: Bool,
    ) async throws {
        let backend = SubscriptionTestBackendRepository()
        let storage = PendingPaymentTestSecurityDatabase()
        let id = try seed(
            backend: backend,
            storage: storage,
        )
        backend.payments[
            id,
        ] = payment(
            id: isDifferentPlan ? id : UUID(),
            state: .succeeded,
            planID: isDifferentPlan ? "annual" : plan.id,
        )
        let root = makeRoot(
            backend: backend,
            storage: storage,
        )
        do {
            _ = try await root.checkPurchase()
            Issue.record(
                "Mismatched evidence must be rejected",
            )
        } catch SubscriptionError.unverifiedTransaction {}
        #expect(
            storage.data != nil && root.status == nil,
        )
        #expect(
            backend.statusRequestCount == 0,
        )
    }

    @Test(
        arguments: [false, true],
    )
    func corruptDataOrReadFailureIsRetainedAndRetryable(
        isReadFailed: Bool,
    ) async throws {
        let backend = SubscriptionTestBackendRepository()
        let storage = PendingPaymentTestSecurityDatabase(
            data: "not JSON",
        )
        storage.isReadFailed = isReadFailed
        let root = makeRoot(
            backend: backend,
            storage: storage,
        )
        do {
            _ = try await root.checkPurchase()
            Issue.record(
                "Unavailable stored data must not look absent",
            )
        } catch is CocoaError {
            #expect(
                isReadFailed,
            )
        } catch is DecodingError {
            #expect(
                !isReadFailed,
            )
        }
        #expect(
            storage.data == "not JSON",
        )
        #expect(
            backend.ownerRequestCount == 0 && backend.checkedPayments.isEmpty,
        )
        storage.isReadFailed = false
        let id = try seed(
            backend: backend,
            storage: storage,
        )
        backend.payments[
            id,
        ] = payment(
            id: id,
            state: .pending,
        )
        guard case .pending = try await root.checkPurchase() else {
            Issue.record(
                "Restoration must retry after storage recovery",
            )
            return
        }
        #expect(
            backend.checkedPayments == [id],
        )
    }

    @Test
    func cleanupFailurePreservesConfirmedContextForRetry() async throws {
        let backend = SubscriptionTestBackendRepository()
        let storage = PendingPaymentTestSecurityDatabase()
        let id = try seed(
            backend: backend,
            storage: storage,
        )
        backend.payments[
            id,
        ] = payment(
            id: id,
            state: .succeeded,
        )
        backend.isAccessAvailable = true
        storage.isRemovalFailed = true
        let root = makeRoot(
            backend: backend,
            storage: storage,
        )
        do {
            _ = try await root.checkPurchase()
            Issue.record(
                "Cleanup failure must propagate",
            )
        } catch is CocoaError {}
        #expect(
            storage.data != nil,
        )
        storage.isRemovalFailed = false
        guard case .completed = try await root.checkPurchase() else {
            Issue.record(
                "Cleanup retry must retain confirmation",
            )
            return
        }
        #expect(
            storage.data == nil && backend.checkedPayments == [id],
        )
    }

    @Test
    func concurrentRestorationSharesOneReadAndOwnerLookup() async throws {
        let backend = SubscriptionTestBackendRepository()
        let storage = PendingPaymentTestSecurityDatabase()
        let id = try seed(
            backend: backend,
            storage: storage,
        )
        backend.payments[
            id,
        ] = payment(
            id: id,
            state: .pending,
        )
        let (entered, enteredContinuation) = AsyncStream<Void>.makeStream()
        let (resume, resumeContinuation) = AsyncStream<Void>.makeStream()
        storage.onRead = {
            enteredContinuation.yield(
                (),
            )
            for await _ in resume {
                break
            }
        }
        let root = makeRoot(
            backend: backend,
            storage: storage,
        )
        let first = Task {
            try await root.checkPurchase()
        }
        for await _ in entered {
            break
        }
        let second = Task {
            try await root.checkPurchase()
        }
        for _ in 0 ..< 10 {
            await Task.yield()
        }
        #expect(
            storage.readCount == 1,
        )
        resumeContinuation.finish()
        _ = try await first.value
        _ = try await second.value
        #expect(
            storage.readCount == 1 && backend.ownerRequestCount == 1,
        )
    }

    @Test
    func replacementDuringForeignOwnerCleanupIsPreservedAndRestoredOnRetry() async throws {
        let backend = SubscriptionTestBackendRepository()
        let storage = PendingPaymentTestSecurityDatabase()
        _ = try seed(
            backend: backend,
            storage: storage,
        )
        backend.ownerID = UUID()
        let replacementID = UUID()
        let replacement = try encode(
            pending: BillingPendingPayment(
                ownerId: backend.ownerID,
                paymentId: replacementID,
                plan: plan,
            ),
        )
        storage.onRemove = {
            storage.data = replacement
            storage.onRemove = nil
        }
        let root = makeRoot(
            backend: backend,
            storage: storage,
        )
        do {
            _ = try await root.checkPurchase()
            Issue.record(
                "Concurrent replacement must cancel stale cleanup",
            )
        } catch is CancellationError {}
        #expect(
            storage.data == replacement && backend.checkedPayments.isEmpty,
        )
        backend.payments[
            replacementID,
        ] = payment(
            id: replacementID,
            state: .pending,
        )
        _ = try await root.checkPurchase()
        #expect(
            backend.checkedPayments == [replacementID],
        )
    }

    @Test
    func ownerRecoveryDuringVerificationCannotDeleteNewOwnersPaymentOrPublishOldAccess() async throws {
        let backend = SubscriptionTestBackendRepository()
        let storage = PendingPaymentTestSecurityDatabase()
        let id = try seed(
            backend: backend,
            storage: storage,
        )
        backend.payments[
            id,
        ] = payment(
            id: id,
            state: .succeeded,
        )
        let (entered, enteredContinuation) = AsyncStream<Void>.makeStream()
        let (resume, resumeContinuation) = AsyncStream<Void>.makeStream()
        backend.onCheckPayment = {
            enteredContinuation.yield(
                (),
            )
            for await _ in resume {
                break
            }
        }
        let root = makeRoot(
            backend: backend,
            storage: storage,
        )
        let oldCheck = Task {
            try await root.checkPurchase()
        }
        for await _ in entered {
            break
        }
        backend.ownerID = UUID()
        _ = try await root.recover(
            key: "new-owner-key",
        )
        let replacementID = try seed(
            backend: backend,
            storage: storage,
        )
        let replacement = storage.data
        resumeContinuation.finish()
        do {
            _ = try await oldCheck.value
            Issue.record(
                "Old owner's check must be discarded",
            )
        } catch is CancellationError {}
        #expect(
            storage.data == replacement && backend.statusRequestCount == 0,
        )
        backend.onCheckPayment = nil
        backend.payments[
            replacementID,
        ] = payment(
            id: replacementID,
            state: .pending,
        )
        _ = try await root.checkPurchase()
        #expect(
            backend.checkedPayments == [id, replacementID],
        )
    }

    private func seed(
        backend: SubscriptionTestBackendRepository,
        storage: PendingPaymentTestSecurityDatabase,
    ) throws -> UUID {
        let id = UUID()
        storage.identity = BillingIdentityDB(
            ownerId: backend.ownerID,
            accessToken: "fixture",
        )
        storage.data = try encode(
            pending: BillingPendingPayment(
                ownerId: backend.ownerID,
                paymentId: id,
                plan: plan,
            ),
        )
        return id
    }

    private func makeRoot(
        backend: SubscriptionTestBackendRepository,
        storage: DSecurityDatabaseProtocol,
        provider: SubscriptionRepositoryProtocol? = nil,
    ) -> SubscriptionRootViewModel {
        let selected = provider ?? SubscriptionTestRepository(
            backend: backend,
            source: .robokassa,
        )
        return SubscriptionRootViewModel(
            container: makeSubscriptionTestContainer(
                backend: backend,
                storeKit: selected,
                robokassa: selected,
                getStorefrontCountryCode: {
                    "RUS"
                },
                securityDatabase: storage,
            ),
        )
    }

    private func payment(
        id: UUID,
        state: BillingPaymentState,
        planID: String = "monthly",
    ) -> BillingPaymentResponse {
        BillingPaymentResponse(
            id: id,
            planId: planID,
            status: state,
            confirmationUrl: nil,
            paymentMethodType: nil,
        )
    }

    private func encode(
        pending: BillingPendingPayment,
    ) throws -> String {
        try String(
            decoding: JSONEncoder().encode(
                pending,
            ),
            as: UTF8.self,
        )
    }

    private func decode(
        data: String,
    ) throws -> BillingPendingPayment {
        try JSONDecoder().decode(
            BillingPendingPayment.self,
            from: Data(
                data.utf8,
            ),
        )
    }
}
