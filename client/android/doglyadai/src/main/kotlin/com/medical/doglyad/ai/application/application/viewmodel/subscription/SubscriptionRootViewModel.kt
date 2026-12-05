package com.medical.doglyad.ai.application.viewmodel.subscription

import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.viewmodel.DStateViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.repository.*
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SubscriptionRootViewModel
constructor(
    private val container: DependencyContainer,
    private val getStoredSettingsAI: () -> SettingsAI = {
        container.initialSettingsAI
    },
) :
    DStateViewModel<SubscriptionRootStateInterface>(
        container.initialSubscriptionStatus?.let(
            ::SubscriptionRootActiveState,
        ) ?: SubscriptionRootInactiveState(),
    ) {
    private val repositoryFactory = container.subscriptionRepositoryFactory
    private var reconciliationTask: Job? = null
    private var purchaseTask: Deferred<SubscriptionPurchaseOutcome>? = null
    private var purchaseID: UUID? = null
    private var identityOperationID: UUID? = null
    private var pendingPurchaseID: UUID? = null
    private var pendingPlan: SubscriptionPlan? = null
    private var pendingContext: SubscriptionPurchaseContextInterface? = null
    private var pendingOutcome: SubscriptionPurchaseOutcome = SubscriptionPurchaseOutcome.Pending
    private var identityRevision = UUID.randomUUID()
    private var isInitialized = false
    private var isPendingRestored = false
    private val restorationLock = Mutex()

    val status: SubscriptionStatus?
        get() =
            when (val current = state.value) {
                is SubscriptionRootActiveState -> current.status
                is SubscriptionRootInactiveState -> null
            }

    fun onInit() {
        if (isInitialized) return
        isInitialized = true
        onResume()
    }

    fun onResume() {
        if (container.applicationConfig.subscriptionMode.isFullAccess) return
        if (reconciliationTask?.isActive == true) return
        reconciliationTask =
            viewModelScope.launch {
                try {
                    fetchStatus()
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                _: Exception,
                ) {}
            }
    }

    suspend fun purchase(
        plan: SubscriptionPlan,
        isAutoRenewing: Boolean = true,
    ): SubscriptionPurchaseOutcome {
        if (container.applicationConfig.subscriptionMode.isFullAccess)
            throw SubscriptionError.offeringsUnavailable
        if (purchaseID != null || identityOperationID != null)
            throw SubscriptionError.purchasePending
        restorePendingPayment()
        if (pendingPlan?.id == plan.id && pendingPlan?.source == plan.source) {
            when (checkPendingPurchase { it.resume() }) {
                is SubscriptionPurchaseOutcome.Completed -> return checkPurchase()
                SubscriptionPurchaseOutcome.Pending -> return SubscriptionPurchaseOutcome.Pending
                SubscriptionPurchaseOutcome.Cancelled -> clearPendingPurchase()
                null -> Unit
            }
        }
        currentCoroutineContext().ensureActive()
        val selected = repositoryFactory.make()
        currentCoroutineContext().ensureActive()
        if (purchaseID != null || identityOperationID != null)
            throw SubscriptionError.purchasePending
        val id = UUID.randomUUID()
        val revision = identityRevision
        purchaseID = id
        pendingPurchaseID = id
        pendingPlan = plan
        pendingContext = null
        pendingOutcome = SubscriptionPurchaseOutcome.Pending
        val task =
            viewModelScope.async(
                start = CoroutineStart.LAZY,
            ) {
                val result =
                    selected.purchase(
                        plan,
                        isAutoRenewing,
                    ) { context ->
                        if (purchaseID == id && identityRevision == revision && isActive)
                            pendingContext = context
                    }
                currentCoroutineContext().ensureActive()
                if (identityRevision != revision || pendingPurchaseID != id)
                    throw CancellationException()
                when (result) {
                    is SubscriptionPurchaseOutcome.Completed -> {
                        pendingOutcome = result
                        resolvePendingPurchase(
                            fetchStatus(),
                        )
                    }
                    SubscriptionPurchaseOutcome.Pending -> result
                    SubscriptionPurchaseOutcome.Cancelled -> {
                        clearPendingPurchase()
                        result
                    }
                }
            }
        purchaseTask = task
        try {
            return task.await()
        } catch (
        error: CancellationException,
        ) {
            task.cancel()
            throw error
        } finally {
            if (purchaseID == id) {
                purchaseID = null
                purchaseTask = null
                if (pendingContext == null) isPendingRestored = false
            }
        }
    }

    suspend fun restorePurchases(): SubscriptionRestoreStrategy {
        if (purchaseID != null || identityOperationID != null)
            throw SubscriptionError.purchasePending
        identityOperationID = UUID.randomUUID()
        try {
            when (status?.source) {
                SubscriptionSource.robokassa ->
                    return SubscriptionRestoreStrategy.RecoveryKeyRequired
                SubscriptionSource.apple -> throw SubscriptionError.offeringsUnavailable
                null -> Unit
            }
            val selected = repositoryFactory.make()
            currentCoroutineContext().ensureActive()
            val strategy = selected.restorePurchases()
            when (strategy) {
                is SubscriptionRestoreStrategy.Completed -> {
                    if (strategy.isOwnerChanged) invalidateIdentity()
                    fetchStatus()
                }
                SubscriptionRestoreStrategy.RecoveryKeyRequired -> Unit
            }
            return strategy
        } finally {
            identityOperationID = null
        }
    }

    suspend fun manageSubscription() {

        throw SubscriptionError.offeringsUnavailable
    }

    suspend fun requestRefund() {
        throw SubscriptionError.offeringsUnavailable
    }

    suspend fun setAutoRenewal(
        isAutoRenewing: Boolean,
    ) {
        if (purchaseID != null || identityOperationID != null)
            throw SubscriptionError.purchasePending
        identityOperationID = UUID.randomUUID()
        val revision = identityRevision
        try {
            val value =
                container.subscriptionBackendRepository
                    .setAutoRenewal(
                        isAutoRenewing,
                        container.applicationConfig
                            .entitlements,
                    )
            if (identityRevision != revision) throw CancellationException()
            update(
                value,
            )
        } finally {
            identityOperationID = null
        }
    }

    suspend fun recover(
        key: String,
    ): SubscriptionStatus? {
        if (purchaseID != null || identityOperationID != null)
            throw SubscriptionError.purchasePending
        identityOperationID = UUID.randomUUID()
        try {
            val value =
                container.subscriptionBackendRepository
                    .recover(
                        key,
                        container.applicationConfig
                            .entitlements,
                    )
            invalidateIdentity()
            update(
                value,
            )
            return value
        } finally {
            identityOperationID = null
        }
    }

    suspend fun fetchStatus(): SubscriptionStatus? {
        if (container.applicationConfig.subscriptionMode.isFullAccess) return null
        val revision = identityRevision
        restorePendingPayment()
        if (pendingContext != null) checkPendingPurchase { it.check() }
        val value =
            container.subscriptionBackendRepository
                .fetchStatus(
                    container.applicationConfig.entitlements,
                )
        if (identityRevision != revision) throw CancellationException()
        update(
            value,
        )
        return value
    }

    suspend fun checkPurchase(): SubscriptionPurchaseOutcome {
        restorePendingPayment()
        val pendingID = pendingPurchaseID
        return when (checkPendingPurchase { it.check() }) {
            SubscriptionPurchaseOutcome.Pending,
            null -> SubscriptionPurchaseOutcome.Pending
            SubscriptionPurchaseOutcome.Cancelled -> {
                clearPendingPurchase()
                SubscriptionPurchaseOutcome.Cancelled
            }
            is SubscriptionPurchaseOutcome.Completed -> {
                val value = fetchStatus()
                if (pendingPurchaseID != pendingID) SubscriptionPurchaseOutcome.Pending
                else
                    resolvePendingPurchase(
                        value,
                    )
            }
        }
    }

    fun observeStatus(): Flow<SubscriptionStatus?> =
        state.map {
            when (it) {
                is SubscriptionRootActiveState -> it.status
                is SubscriptionRootInactiveState -> null
            }
        }

    fun resolveSettingsAI(): SettingsAI {
        val config = container.applicationConfig.ultrasound.neuralModel
        val stored = getStoredSettingsAI()
        return if (
            container.applicationConfig.subscriptionMode.isFullAccess ||
                status?.isReportGenerationSettingsAvailable == true
        )
            stored.copy(
                temperature =
                    stored.temperature ?: config.temperature,
                maxTokens =
                    stored.maxTokens ?: config.maxTokens,
            )
        else
            stored.copy(
                isMarkdown = false,
                temperature = config.temperature,
                maxTokens = config.maxTokens,
            )
    }

    suspend fun refreshStatus() {
        try {
            fetchStatus()
        } catch (
        error: CancellationException,
        ) {
            throw error
        } catch (
        _: Exception,
        ) {}
    }

    fun update(
        status: SubscriptionStatus?,
    ) {
        emit(
            status?.let(
                ::SubscriptionRootActiveState,
            ) ?: SubscriptionRootInactiveState(),
        )
    }

    private fun invalidateIdentity() {
        identityRevision = UUID.randomUUID()
        pendingPurchaseID = null
        pendingPlan = null
        pendingContext = null
        pendingOutcome = SubscriptionPurchaseOutcome.Pending
        isPendingRestored = false
        purchaseTask?.cancel()
    }

    private suspend fun resolvePendingPurchase(
        status: SubscriptionStatus?,
    ): SubscriptionPurchaseOutcome {
        if (pendingContext == null) return SubscriptionPurchaseOutcome.Pending
        return when (pendingOutcome) {
            SubscriptionPurchaseOutcome.Pending -> SubscriptionPurchaseOutcome.Pending
            SubscriptionPurchaseOutcome.Cancelled -> {
                clearPendingPurchase()
                SubscriptionPurchaseOutcome.Cancelled
            }
            is SubscriptionPurchaseOutcome.Completed -> {
                if (status == null) SubscriptionPurchaseOutcome.Pending
                else {
                    clearPendingPurchase()
                    SubscriptionPurchaseOutcome.Completed(
                        status,
                    )
                }
            }
        }
    }

    private suspend fun clearPendingPurchase() {
        val revision = identityRevision
        val pendingID = pendingPurchaseID
        val data = container.securityDatabase.getPendingPaymentData()
        if (identityRevision != revision || pendingPurchaseID != pendingID)
            throw CancellationException()
        if (
            !container.securityDatabase
                .removePendingPaymentData(
                    data,
                )
        )
            throw CancellationException()
        if (identityRevision != revision || pendingPurchaseID != pendingID)
            throw CancellationException()
        pendingPurchaseID = null
        pendingPlan = null
        pendingContext = null
        pendingOutcome = SubscriptionPurchaseOutcome.Pending
    }

    private suspend fun checkPendingPurchase(
        operation:
            suspend (
                SubscriptionPurchaseContextInterface
            ) -> SubscriptionPurchaseOutcome?,
    ): SubscriptionPurchaseOutcome? {
        val context = pendingContext ?: return null
        if (pendingOutcome != SubscriptionPurchaseOutcome.Pending) return pendingOutcome
        val revision = identityRevision
        val pendingID = pendingPurchaseID
        val result =
            try {
                operation(
                    context,
                )
            } catch (
            error: Exception,
            ) {
                if (identityRevision != revision || pendingPurchaseID != pendingID)
                    throw CancellationException()
                throw error
            }
        if (identityRevision != revision || pendingPurchaseID != pendingID)
            throw CancellationException()
        if (pendingOutcome != SubscriptionPurchaseOutcome.Pending) return pendingOutcome
        if (result != null) pendingOutcome = result
        return result
    }

    private suspend fun restorePendingPayment() =
        restorationLock.withLock {
            if (isPendingRestored) return@withLock
            val revision = identityRevision
            val data = container.securityDatabase.getPendingPaymentData()
            if (data != null) {
                val pending =
                    container.json.decodeFromString<
                        BillingPendingPayment
                    >(
                        data,
                    )
                val ownerID = container.subscriptionBackendRepository.fetchOwnerID()
                currentCoroutineContext().ensureActive()
                if (revision != identityRevision) throw CancellationException()
                if (pending.ownerId != ownerID) {
                    if (
                        !container.securityDatabase
                            .removePendingPaymentData(
                                data,
                            )
                    )
                        throw CancellationException()
                } else {
                    pendingPurchaseID = UUID.randomUUID()
                    pendingPlan = pending.plan
                    pendingContext =
                        SubscriptionRobokassaPurchaseContext(
                            container
                                .subscriptionBackendRepository,
                            pending.paymentId,
                            pending.plan.id,
                        )
                    pendingOutcome = SubscriptionPurchaseOutcome.Pending
                }
            }
            currentCoroutineContext().ensureActive()
            if (revision != identityRevision) throw CancellationException()
            isPendingRestored = true
        }
}

val LocalSubscriptionRootViewModel =
    androidx.compose.runtime.staticCompositionLocalOf<SubscriptionRootViewModel> {
        error(
            "SubscriptionRootViewModel is provided by MainRootView",
        )
    }
