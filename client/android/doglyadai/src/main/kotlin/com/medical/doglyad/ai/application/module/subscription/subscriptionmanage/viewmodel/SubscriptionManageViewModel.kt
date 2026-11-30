package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.ui.graphics.*
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.subscriptionautorenewaldisabling.*
import com.medical.doglyad.ai.module.subscriptionchange.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import io.ivangalkindeveloper.router.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class SubscriptionManageViewModel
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
    private val copyRecoveryKey: (String) -> Unit,
    private val openMail: (String, String, String) -> Unit,
    private val fetchSubscriptionStatus: suspend () -> SubscriptionStatus? = {
        container.subscriptionBackendRepository.fetchStatus(
            container.applicationConfig.entitlements,
        )
    },
    private val fetchProducts: suspend () -> BillingProductsResponse = {
        container.subscriptionBackendRepository.fetchPlans()
    },
    private val manageSubscription: suspend () -> Unit = {
        throw UnsupportedOperationException(
            "StoreKit management is unavailable on Android",
        )
    },
    private val restorePurchases:
        suspend () -> SubscriptionRestoreStrategy,
    private val requestRefund: suspend () -> Unit = {
        throw UnsupportedOperationException(
            "StoreKit refunds are unavailable on Android",
        )
    },
) :
    DModuleViewModel<SubscriptionManageStateInterface>(
        SubscriptionManageCatalogLoadingState(),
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
                AnalyticsScreen.subscriptionManage,
            ),
    ) {
    private var lastTask: Job? = null

    val isFixedPreview: Boolean
        get() = isPreviewSnapshot

    val isProcessing: Boolean
        get() =
            when (state.value) {
                is SubscriptionManageLoadingState -> true
                else -> false
            }

    val manageTitle: String
        get() = l10n[L10NKey.subscriptionManageManageButton]

    val manageDescription: String
        get() = l10n[L10NKey.subscriptionManageAppleManageDescription]

    val isManageAvailable: Boolean
        get() = false

    val isChangePlanAvailable: Boolean
        get() = !isProcessing

    val refundDescription: String
        get() = l10n[L10NKey.subscriptionManageRobokassaRefundDescription]

    private val content: SubscriptionManageSuccessState?
        get() =
            when (val current = state.value) {
                is SubscriptionManageSuccessState -> current
                is SubscriptionManageLoadingState -> current.previousState
                is SubscriptionManageErrorState -> current.previousState
            }

    override fun onInit() {
        load()
    }

    override fun onReappear() {
        when (state.value) {
            is SubscriptionManageCatalogLoadingState -> if (lastTask?.isActive != true) load()
            else ->
                onSubscriptionChanged(
                    subscriptionStatus,
                )
        }
    }

    override fun onSubscriptionChanged(
        status: SubscriptionStatus?,
    ) {
        super.onSubscriptionChanged(
            status,
        )
        when (val current = state.value) {
            is SubscriptionManageSuccessState ->
                showContent(
                    current.catalog,
                    status,
                )
            is SubscriptionManageErrorState ->
                current.previousState?.let { previous ->
                    emit(
                        SubscriptionManageErrorState(
                            resolvedContent(
                                previous.catalog,
                                status,
                            ) ?: previous,
                            current.errorDescription,
                        ),
                    )
                }
            is SubscriptionManageLoadingState -> Unit
        }
    }

    override fun onDisappear() {
        super.onDisappear()
        lastTask?.cancel()
        when (val current = state.value) {
            is SubscriptionManageLoadingState ->
                current.previousState?.let {
                    showContent(
                        it.catalog,
                        subscriptionStatus,
                    )
                }
            else -> Unit
        }
    }

    fun onTapBack() {
        if (router.state.value.screenEntries.isEmpty()) return
        cancelOperationTask()
        lastTask?.cancel()
        analytics.buttonTapped(
            AnalyticsButton.subscriptionManageBack,
        )
        coordinator.pop()
    }

    fun onTapChangeType() {
        if (!isChangePlanAvailable) return
        analytics.buttonTapped(
            AnalyticsButton.subscriptionManageChangeType,
            AnalyticsParameters.subscription(
                subscriptionStatus?.type,
            ),
        )
        val status = subscriptionStatus
        if (status == null)
            coordinator.screen(
                ScreenType.subscriptionPaywall,
            )
        else
            coordinator.sheet(
                SheetType.subscriptionChange,
                SubscriptionChangeArguments(
                    status.source,
                ),
            )
    }

    fun onTapRestore() {
        if (!isProcessing) restoreAccess()
    }

    fun onTapSubscriptionManage() {
        if (isManageAvailable)
            perform(
                ::SubscriptionManageManagementLoadingState,
                manageSubscription,
            )
    }

    fun onTapDisableAutoRenewal() {
        val status = subscriptionStatus ?: return
        if (isProcessing || status.source != SubscriptionSource.robokassa || !status.isAutoRenewing)
            return
        coordinator.sheet(
            SheetType.subscriptionAutoRenewalDisabling,
            SubscriptionAutoRenewalDisablingArguments(
                ::onRefresh,
            ),
        )
    }

    fun onTapCopyRecoveryKey() {
        if (isProcessing) return
        performLocalOperation(
            execute = {
                container.subscriptionBackendRepository.fetchRecoveryKey()
            },
            onSuccess = { key ->
                copyRecoveryKey(
                    key,
                )
                messager.show(
                    DMessageType.success,
                    l10n[
                        L10NKey
                            .subscriptionManageRecoveryCopiedDescription],
                )
            },
            onFailure = {
                fail(
                    content,
                )
            },
        )
    }

    fun onTapSupport() {
        if (isProcessing) return
        openMail(
            l10n[L10NKey.subscriptionManageTitle],
            "",
            container.applicationConfig.contactEmail,
        )
    }

    fun onTapRefund() {

        onTapSupport()
    }

    fun onTapRetry() {
        if (!isProcessing) load()
    }

    fun onRefresh() {
        if (isProcessing || content == null) return
        perform(
            ::SubscriptionManageRefreshLoadingState,
            {
                val status = fetchSubscriptionStatus()
                currentCoroutineContext().ensureActive()
                onSubscriptionStatusUpdated(
                    status,
                )
            },
        )
    }

    fun summaryTextColor(
        type: SubscriptionType,
        theme: DTheme,
    ): Color =
        when (type) {
            SubscriptionType.base -> theme.color.grayscaleHeader
            SubscriptionType.pro -> Color.White
        }

    fun summarySecondaryTextColor(
        type: SubscriptionType,
        theme: DTheme,
    ): Color =
        when (type) {
            SubscriptionType.base -> theme.color.grayscaleLabel
            SubscriptionType.pro -> theme.color.grayscaleInput
        }

    fun summaryFeatureIconColor(
        type: SubscriptionType,
        theme: DTheme,
    ): Color =
        when (type) {
            SubscriptionType.base -> theme.color.successDefault
            SubscriptionType.pro -> theme.color.successBackgroundStrong
        }

    fun summaryBackgroundGradient(
        type: SubscriptionType,
        theme: DTheme,
    ): Brush? =
        when (type) {
            SubscriptionType.base -> null
            SubscriptionType.pro -> theme.color.gradientPrimaryWeak
        }

    fun summaryBackgroundOverlayColor(
        type: SubscriptionType,
        theme: DTheme,
    ): Color =
        when (type) {
            SubscriptionType.base -> Color.Transparent
            SubscriptionType.pro ->
                theme.color.primaryDefaultStrong.copy(
                    alpha = .6f,
                )
        }

    fun summaryTitleShimmering(
        type: SubscriptionType,
    ): Boolean =
        when (type) {
            SubscriptionType.base -> false
            SubscriptionType.pro -> true
        }

    fun expirationDescription(
        status: SubscriptionStatus,
    ): String? =
        status.expiresAt?.let { expiration ->
            val date =
                DateTimeFormatter.ofLocalizedDate(
                        FormatStyle.LONG,
                    )
                    .withLocale(
                        l10n.locale,
                    )
                    .withZone(
                        ZoneId.systemDefault(),
                    )
                    .format(
                        Instant.parse(
                            expiration,
                        ),
                    )
            l10n.text(
                L10NKey
                    .subscriptionManagePaidUntilDescription,
                mapOf(
                    L10NParameter.date to date,
                ),
            )
        }

    private fun restoreAccess() {
        cancelOperationTask()
        analytics.buttonTapped(
            AnalyticsButton.subscriptionManageRestoreStarted,
        )
        var notice: String? = null
        perform(
            ::SubscriptionManageRestoreLoadingState,
            {
                val strategy = restorePurchases()
                currentCoroutineContext().ensureActive()
                when (strategy) {
                    is SubscriptionRestoreStrategy.Completed -> {
                        if (subscriptionStatus == null)
                            notice = l10n[L10NKey.subscriptionManageNoPurchasesDescription]
                        analytics.actionCompleted(
                            AnalyticsAction
                                .subscriptionManageRestoreCompleted,
                        )
                    }
                    SubscriptionRestoreStrategy.RecoveryKeyRequired ->
                        coordinator.screen(
                            ScreenType.subscriptionRecovery,
                        )
                }
            },
            { notice },
        )
    }

    private fun resolvedContent(
        catalog: BillingProductsResponse,
        status: SubscriptionStatus?,
        notice: String? = null,
    ): SubscriptionManageSuccessState? {
        if (status == null)
            return SubscriptionManageInactiveState(
                catalog,
                notice,
            )
        val tier = catalog.tiers.firstOrNull { it.id == status.type } ?: return null
        return SubscriptionManageActiveState(
            catalog,
            status,
            tier,
        )
    }

    private fun showContent(
        catalog: BillingProductsResponse,
        status: SubscriptionStatus?,
        notice: String? = null,
    ) {
        val next =
            resolvedContent(
                catalog,
                status,
                notice,
            )
        if (next == null)
            fail(
                content,
            )
        else
            emit(
                next,
            )
    }

    private fun load() {
        lastTask?.cancel()
        emit(
            SubscriptionManageCatalogLoadingState(
                content,
            ),
        )
        val loading = state.value
        lastTask =
            viewModelScope.launch {
                try {
                    val status = fetchSubscriptionStatus()
                    ensureActive()
                    val catalog = fetchProducts()
                    if (!isActive || state.value !== loading) return@launch
                    onSubscriptionStatusUpdated(
                        status,
                    )
                    showContent(
                        catalog,
                        status,
                    )
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (isActive && state.value === loading)
                        fail(
                            content,
                        )
                }
            }
    }

    private fun fail(
        previous: SubscriptionManageSuccessState?,
    ) {
        emit(
            SubscriptionManageErrorState(
                previous,
                l10n[L10NKey.errorUnknownDescription],
            ),
        )
        messager.showUnknownError(
            l10n,
        )
    }

    private fun perform(
        loadingType:
            (
                SubscriptionManageSuccessState?
            ) -> SubscriptionManageLoadingState,
        operation: suspend () -> Unit,
        noSubscriptionNotice: () -> String? = { null },
    ) {
        if (isProcessing) return
        val previous = content ?: return
        cancelOperationTask()
        emit(
            loadingType(
                previous,
            ),
        )
        val loading = state.value
        val task =
            viewModelScope.launch(
                start = CoroutineStart.LAZY,
            ) {
                try {
                    ensureActive()
                    if (state.value !== loading) return@launch
                    operation()
                    if (isActive && state.value === loading)
                        showContent(
                            previous.catalog,
                            subscriptionStatus,
                            noSubscriptionNotice(),
                        )
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (isActive && state.value === loading)
                        fail(
                            resolvedContent(
                                previous.catalog,
                                subscriptionStatus,
                            ) ?: previous,
                        )
                } finally {
                    if (operationTask == coroutineContext[Job]) operationTask = null
                }
            }
        operationTask = task
        task.start()
    }
}
