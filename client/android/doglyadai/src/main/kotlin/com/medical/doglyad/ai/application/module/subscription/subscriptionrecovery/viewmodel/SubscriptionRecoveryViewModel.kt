package com.medical.doglyad.ai.module.subscriptionrecovery

import androidx.compose.runtime.*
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

class SubscriptionRecoveryViewModel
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
    private val arguments: SubscriptionRecoveryArguments,
    private val recover:
        suspend (String) -> SubscriptionStatus?,
) :
    DModuleViewModel<SubscriptionRecoveryStateInterface>(
        SubscriptionRecoveryInitialState(),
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
                AnalyticsScreen.subscriptionRecovery,
            ),
    ) {
    var focus by
        mutableStateOf<SubscriptionRecoveryFocus?>(
            null,
        )
        private set

    val recoveryTextController = DTextFieldController()

    private val isProcessing: Boolean
        get() =
            when (state.value) {
                is SubscriptionRecoveryRestoreLoadingState -> true
                is SubscriptionRecoveryInitialState -> false
            }

    override fun onDisappear() {
        super.onDisappear()
        emit(
            SubscriptionRecoveryInitialState(),
        )
    }

    fun onTapBack() {
        if (router.state.value.screenEntries.isEmpty()) return
        cancelOperationTask()
        coordinator.pop()
    }

    fun onFocusChanged(
        focus: SubscriptionRecoveryFocus?,
    ) {
        this.focus = focus
    }

    fun unfocus() {
        focus = null
    }

    fun onTapRestore() {
        if (isProcessing) return
        unfocus()
        val key = recoveryTextController.text.trim()
        emit(
            SubscriptionRecoveryRestoreLoadingState(),
        )
        val loading = state.value
        operationTask =
            viewModelScope.launch {
                try {
                    ensureActive()
                    if (state.value !== loading) return@launch
                    val status =
                        recover(
                            key,
                        )
                    if (!isActive || state.value !== loading) return@launch
                    onSubscriptionStatusUpdated(
                        status,
                    )
                    if (status == null) {
                        emit(
                            SubscriptionRecoveryInitialState(),
                        )
                        messager.show(
                            DMessageType.error,
                            l10n[
                                L10NKey
                                    .subscriptionRecoveryNoActiveTitle],
                            l10n[
                                L10NKey
                                    .subscriptionRecoveryNoActiveDescription],
                        )
                        return@launch
                    }
                    messager.show(
                        DMessageType.success,
                        l10n[
                            L10NKey
                                .subscriptionRecoverySuccessTitle],
                        l10n[
                            L10NKey
                                .subscriptionRecoverySuccessDescription],
                    )
                    coordinator.pop()
                    arguments.onRecovered()
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (!isActive || state.value !== loading) return@launch
                    emit(
                        SubscriptionRecoveryInitialState(),
                    )
                    messager.showUnknownError(
                        l10n,
                    )
                }
            }
    }
}
