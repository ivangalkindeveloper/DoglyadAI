package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.ui.text.*
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DMessager
import io.ivangalkindeveloper.router.*
import java.util.UUID
import kotlinx.coroutines.*

class SubscriptionPaywallViewModel
constructor(
    private val messager: DMessager,
    container: DependencyContainer,
    router: DRouter,
    getSubscriptionStatus: () -> SubscriptionStatus?,
    observeSubscriptionStatus:
        () -> kotlinx.coroutines.flow.Flow<
                SubscriptionStatus?
            >,
    onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
    getSettingsAI: () -> SettingsAI,
    onRefreshSubscriptionStatus: suspend () -> Unit,
    private val purchase:
        suspend (
            SubscriptionPlan, Boolean,
        ) -> SubscriptionPurchaseOutcome,
    private val restorePurchases:
        suspend () -> SubscriptionRestoreStrategy,
    private val checkPurchase:
        suspend () -> SubscriptionPurchaseOutcome,
    private val waitForPaymentCheck: suspend () -> Unit = {
        delay(
            3000,
        )
    },
) :
    DModuleViewModel<SubscriptionPaywallStateInterface>(
        SubscriptionPaywallCatalogLoadingState(),
        container = container,
        router = router,
        getSubscriptionStatus = getSubscriptionStatus,
        observeSubscriptionStatus =
            observeSubscriptionStatus,
        getSettingsAI = getSettingsAI,
        onRefreshSubscriptionStatus =
            onRefreshSubscriptionStatus,
        onSubscriptionStatusUpdated =
            onSubscriptionStatusUpdated,
        analyticsDestination =
            AnalyticsRouteDestination.Screen(
                AnalyticsScreen.subscriptionPaywall,
            ),
    ) {
    private val isInitiallySubscribed = getSubscriptionStatus() != null
    private val presentationPath = router.state.value.currentScreenEntry.key
    private val repositoryFactory = container.subscriptionRepositoryFactory
    private var paymentCheckID: UUID? = null
    private var paymentCheckTask: Job? = null
    private var catalogTask: Job? = null

    val isDismissible: Boolean
        get() = router.state.value.screenEntries.isNotEmpty()

    val isProcessing: Boolean
        get() =
            when (state.value) {
                is SubscriptionPaywallCatalogLoadingState,
                is SubscriptionPaywallPurchaseLoadingState,
                is SubscriptionPaywallRestoreLoadingState -> true
                else -> false
            }

    val isContinueEnabled: Boolean
        get() = isCurrentPresentation && selectableContent?.selectedPlan != null

    val isRestoreDisabled: Boolean
        get() =
            when (restoreSource) {
                SubscriptionSource.apple -> true
                SubscriptionSource.robokassa -> false
                null -> true
            }

    private val isCurrentPresentation: Boolean
        get() = router.state.value.currentScreenEntry.key == presentationPath

    private val restoreSource: SubscriptionSource?
        get() =
            when (val current = state.value) {
                is SubscriptionPaywallContentState -> current.selectedPlan?.source
                else -> null
            }

    private val selectableContent: SubscriptionPaywallSuccessState?
        get() =
            when (val current = state.value) {
                is SubscriptionPaywallSuccessState -> current
                is SubscriptionPaywallOperationErrorState ->
                    when (val previous = current.previousState) {
                        is SubscriptionPaywallSuccessState -> previous
                        else ->
                            SubscriptionPaywallSuccessState(
                                current,
                            )
                    }
                else -> null
            }

    override fun onInit() {
        requestCatalog()
    }

    override fun onReappear() {
        when (val current = state.value) {
            is SubscriptionPaywallCatalogLoadingState ->
                requestCatalog(
                    current.previousState,
                )
            is SubscriptionPaywallPaymentPendingState -> observePendingPayment()
            else -> Unit
        }
    }

    override fun onSubscriptionChanged(
        status: SubscriptionStatus?,
    ) {
        super.onSubscriptionChanged(
            status,
        )
        if (!isCurrentPresentation) return
        when (state.value) {
            is SubscriptionPaywallPaymentPendingState -> {
                observePendingPayment()
                return
            }
            else -> Unit
        }
        if (status == null || isInitiallySubscribed) return
        when (state.value) {
            is SubscriptionPaywallSuccessState,
            is SubscriptionPaywallCatalogErrorState,
            is SubscriptionPaywallCatalogLoadingState -> dismissSubscriptionPaywall()
            else -> Unit
        }
    }

    override fun onDisappear() {
        super.onDisappear()
        catalogTask?.cancel()
        paymentCheckTask?.cancel()
        paymentCheckTask = null
        paymentCheckID = null
        when (val current = state.value) {
            is SubscriptionPaywallPurchaseLoadingState ->
                emit(
                    SubscriptionPaywallSuccessState(
                        current,
                    ),
                )
            is SubscriptionPaywallRestoreLoadingState ->
                emit(
                    current.previousState,
                )
            else -> Unit
        }
    }

    fun onTapClose() {
        if (!isCurrentPresentation) return
        analytics.buttonTapped(
            AnalyticsButton.subscriptionPaywallCancel,
        )
        dismissSubscriptionPaywall()
    }

    fun onSelectType(
        type: SubscriptionType,
    ) {
        val content = selectableContent ?: return
        if (
            !isCurrentPresentation ||
                content.tiers.none { it.id == type } ||
                content.selectedType == type
        )
            return
        val selectedID = content.plans.firstOrNull { it.type == type }?.id ?: return
        emit(
            content.copy(
                selectedType = type,
                selectedPlanID = selectedID,
            ),
        )
    }

    fun onTapPlan(
        plan: SubscriptionPlan,
    ) {
        val content = selectableContent ?: return
        if (!isCurrentPresentation || plan !in content.displayedPlans) return
        emit(
            content.copy(
                selectedPlanID = plan.id,
            ),
        )
    }

    fun onToggleAutoRenewal() {
        val content = selectableContent ?: return
        if (isCurrentPresentation)
            emit(
                content.copy(
                    isAutoRenewing = !content.isAutoRenewing,
                ),
            )
    }

    fun onTapRetry() {
        if (!isCurrentPresentation) return
        when (val current = state.value) {
            is SubscriptionPaywallContentState ->
                requestCatalog(
                    current,
                )
            is SubscriptionPaywallCatalogErrorState -> requestCatalog()
            else -> Unit
        }
    }

    fun onTapRestore() {
        if (!isCurrentPresentation) return
        val source = restoreSource ?: return
        analytics.buttonTapped(
            AnalyticsButton.subscriptionPaywallRestoreStarted,
        )
        when (source) {
            SubscriptionSource.robokassa -> openRecovery()
            SubscriptionSource.apple -> Unit
        }
    }

    fun legalAttributedText(
        theme: DTheme,
    ): AnnotatedString {
        val config = container.applicationConfig
        val text = l10n[L10NKey.subscriptionPaywallAutoRenewalDescription]
        return buildAnnotatedString {
            append(
                text,
            )
            listOf(
                    L10NKey.subscriptionPaywallPrivacyPolicyLabel to
                        config.legal.privacyPolicyUrl,
                    L10NKey.subscriptionPaywallTermsLabel to
                        config.legal.termsAndConditionsUrl,
                )
                .forEach { (key, url) ->
                    val title = l10n[key]
                    val start =
                        text.indexOf(
                            title,
                        )
                    if (start >= 0)
                        addLink(
                            LinkAnnotation.Clickable(
                                url,
                                TextLinkStyles(
                                    SpanStyle(
                                        color =
                                            theme.color
                                                .primaryDefault,
                                    ),
                                ),
                            ) {
                                onLegalAttributedEnvironment(
                                    url,
                                )
                            },
                            start,
                            start + title.length,
                        )
                }
        }
    }

    fun onLegalAttributedEnvironment(
        url: String,
    ) {
        val config = container.applicationConfig
        when (url) {
            config.legal.privacyPolicyUrl -> onTapPrivacyPolicy()
            config.legal.termsAndConditionsUrl -> onTapTerms()
        }
    }

    fun onTapTerms() {
        val config = container.applicationConfig
        coordinator.sheet(
            SheetType.webDocument,
            com.medical.doglyad.ai.module.webdocument
                .WebDocumentArguments(
                    config.legal.termsAndConditionsUrl,
                    l10n[L10NKey.termsAndConditionsTitle],
                ),
        )
    }

    fun onTapPrivacyPolicy() {
        val config = container.applicationConfig
        coordinator.sheet(
            SheetType.webDocument,
            com.medical.doglyad.ai.module.webdocument
                .WebDocumentArguments(
                    config.legal.privacyPolicyUrl,
                    l10n[L10NKey.privacyPolicyTitle],
                ),
        )
    }

    fun onTapContinue() {
        val content = selectableContent ?: return
        val plan = content.selectedPlan ?: return
        if (!isCurrentPresentation) return
        analytics.buttonTapped(
            AnalyticsButton
                .subscriptionPaywallPurchaseStarted,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.productId to
                        AnalyticsValue.String(
                            plan.id,
                        ),
                ),
            ),
        )
        paymentCheckTask?.cancel()
        paymentCheckTask = null
        paymentCheckID = null
        val purchasing =
            SubscriptionPaywallPurchaseLoadingState(
                content,
                plan,
            )
        emit(
            purchasing,
        )
        operationTask =
            viewModelScope.launch {
                try {
                    val outcome =
                        purchase(
                            plan,
                            content.isAutoRenewing,
                        )
                    if (!isActive || !isCurrentPresentation || state.value !== purchasing)
                        return@launch
                    when (outcome) {
                        SubscriptionPurchaseOutcome.Pending -> {
                            emit(
                                SubscriptionPaywallPaymentPendingState(
                                    content,
                                ),
                            )
                            messager.show(
                                DMessageType.success,
                                l10n[
                                    L10NKey
                                        .subscriptionPaymentPendingDescription],
                            )
                            observePendingPayment()
                        }
                        SubscriptionPurchaseOutcome.Cancelled ->
                            emit(
                                SubscriptionPaywallSuccessState(
                                    content,
                                ),
                            )
                        is SubscriptionPurchaseOutcome.Completed -> {
                            emit(
                                SubscriptionPaywallSuccessState(
                                    content,
                                ),
                            )
                            completePurchase()
                        }
                    }
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (isActive && isCurrentPresentation && state.value === purchasing)
                        fail(
                            content,
                            isPurchaseFailure = true,
                        )
                }
            }
    }

    private fun completePurchase() {
        if (!isCurrentPresentation) return
        analytics.actionCompleted(
            AnalyticsAction.subscriptionPurchaseCompleted,
        )
        messager.show(
            DMessageType.success,
            l10n[
                L10NKey
                    .subscriptionPaywallPurchaseSuccessTitle],
            l10n[
                L10NKey
                    .subscriptionPaywallPurchaseSuccessDescription],
        )
        dismissSubscriptionPaywall()
    }

    private fun openRecovery() {
        coordinator.screen(
            ScreenType.subscriptionRecovery,
            com.medical.doglyad.ai.module.subscriptionrecovery.SubscriptionRecoveryArguments() {
                dismissSubscriptionPaywall()
            },
        )
    }

    private fun observePendingPayment() {
        if (paymentCheckID != null || isPreviewSnapshot) return
        val id = UUID.randomUUID()
        paymentCheckID = id
        paymentCheckTask =
            viewModelScope.launch {
                try {
                    repeat(
                        10,
                    ) {
                        waitForPaymentCheck()
                        ensureActive()
                        if (
                            !isCurrentPresentation ||
                                state.value !is SubscriptionPaywallPaymentPendingState
                        )
                            return@launch
                        val outcome = checkPurchase()
                        if (!isActive || !isCurrentPresentation || paymentCheckID != id)
                            return@launch
                        when (val content = state.value) {
                            is SubscriptionPaywallPaymentPendingState ->
                                when (outcome) {
                                    SubscriptionPurchaseOutcome.Pending -> Unit
                                    SubscriptionPurchaseOutcome.Cancelled -> {
                                        emit(
                                            SubscriptionPaywallSuccessState(
                                                content,
                                            ),
                                        )
                                        return@launch
                                    }
                                    is SubscriptionPurchaseOutcome.Completed -> {
                                        completePurchase()
                                        return@launch
                                    }
                                }
                            else -> return@launch
                        }
                    }
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                _: Exception,
                ) {} finally {
                    if (paymentCheckID == id) {
                        paymentCheckID = null
                        paymentCheckTask = null
                    }
                }
            }
    }

    private fun dismissSubscriptionPaywall() {
        if (!isCurrentPresentation) return
        paymentCheckTask?.cancel()
        paymentCheckTask = null
        paymentCheckID = null
        cancelOperationTask()
        catalogTask?.cancel()
        coordinator.dismissSubscriptionPaywall()
    }

    private fun fail(
        previous: SubscriptionPaywallStateInterface?,
        isPurchaseFailure: Boolean = false,
    ) {
        val description =
            l10n[
                if (isPurchaseFailure) L10NKey.subscriptionPurchaseErrorDescription
                else L10NKey.errorUnknownDescription]
        messager.show(
            DMessageType.error,
            l10n[L10NKey.errorUnknownTitle],
            description,
        )
        emit(
            when (previous) {
                is SubscriptionPaywallOperationErrorState ->
                    SubscriptionPaywallOperationErrorState(
                        description,
                        previous.previousState,
                    )
                is SubscriptionPaywallContentState ->
                    SubscriptionPaywallOperationErrorState(
                        description,
                        previous,
                    )
                else ->
                    SubscriptionPaywallCatalogErrorState(
                        description,
                    )
            },
        )
    }

    private fun requestCatalog(
        previous: SubscriptionPaywallContentState? = null,
    ) {
        catalogTask?.cancel()
        emit(
            SubscriptionPaywallCatalogLoadingState(
                previous,
            ),
        )
        val loading = state.value
        catalogTask =
            viewModelScope.launch {
                try {
                    val repository = repositoryFactory.make()
                    ensureActive()
                    val catalog = repository.fetchCatalog()
                    if (!isActive || !isCurrentPresentation || state.value !== loading)
                        return@launch
                    if (catalog.plans.isEmpty() || catalog.tiers.isEmpty()) {
                        fail(
                            null,
                        )
                        return@launch
                    }
                    val plans =
                        catalog.plans.sortedWith(
                            compareBy(
                                {
                                    periodOrder(
                                        it.period,
                                    )
                                },
                                { it.id },
                            ),
                        )
                    val preferredType = previous?.selectedType ?: SubscriptionType.pro
                    val selectedType =
                        if (plans.any { it.type == preferredType }) preferredType
                        else plans.first().type
                    val available = plans.filter { it.type == selectedType }
                    val selectedID =
                        available.firstOrNull { it.id == previous?.selectedPlanID }?.id
                            ?: available.firstOrNull()?.id
                    emit(
                        SubscriptionPaywallSuccessState(
                            catalog.tiers,
                            plans,
                            selectedType,
                            selectedID,
                            previous?.isAutoRenewing ?: true,
                        ),
                    )
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                _: Exception,
                ) {
                    if (isActive && isCurrentPresentation && state.value === loading)
                        fail(
                            previous,
                        )
                }
            }
    }

    private fun periodOrder(
        period: SubscriptionPeriod,
    ): Int =
        when (period) {
            SubscriptionPeriod.annual -> 0
            SubscriptionPeriod.sixMonth -> 1
            SubscriptionPeriod.monthly -> 2
            SubscriptionPeriod.weekly -> 3
        }
}
