package com.medical.doglyad.ai.module.subscriptionautorenewaldisabling

import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import kotlinx.coroutines.*

class SubscriptionAutoRenewalDisablingViewModel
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
    private val arguments:
        SubscriptionAutoRenewalDisablingArguments,
    private val disableAutoRenewal: suspend () -> Unit,
) :
    DModuleViewModel<
        SubscriptionAutoRenewalDisablingStateInterface
    >(
        SubscriptionAutoRenewalDisablingInitialState(),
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
            AnalyticsRouteDestination.BottomSheet(
                AnalyticsBottomSheet
                    .subscriptionAutoRenewalDisabling,
            ),
    ) {

    private val isProcessing: Boolean
        get() =
            when (state.value) {
                is SubscriptionAutoRenewalDisablingLoadingState -> true
                is SubscriptionAutoRenewalDisablingInitialState -> false
            }

    fun onTapBack() {
        cancelOperationTask()
        coordinator.dismissSheet()
    }

    fun onTapConfirm() {
        if (isProcessing) return
        emit(
            SubscriptionAutoRenewalDisablingLoadingState(),
        )
        val loading = state.value
        operationTask =
            viewModelScope.launch {
                try {
                    ensureActive()
                    disableAutoRenewal()
                    if (!isActive || state.value !== loading) return@launch
                    messager.show(
                        DMessageType.success,
                        l10n[
                            L10NKey
                                .subscriptionAutoRenewalDisablingSuccessTitle],
                        l10n[
                            L10NKey
                                .subscriptionAutoRenewalDisablingSuccessDescription],
                    )
                    coordinator.dismissSheet()
                    arguments.onDisableSuccess?.invoke()
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (!isActive || state.value !== loading) return@launch
                    emit(
                        SubscriptionAutoRenewalDisablingInitialState(),
                    )
                    messager.showUnknownError(
                        l10n,
                    )
                }
            }
    }
}
