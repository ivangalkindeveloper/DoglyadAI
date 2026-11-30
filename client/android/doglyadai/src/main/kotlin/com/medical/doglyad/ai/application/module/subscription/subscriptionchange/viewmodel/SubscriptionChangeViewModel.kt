package com.medical.doglyad.ai.module.subscriptionchange

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class SubscriptionChangeViewModel
constructor(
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
    private val arguments: SubscriptionChangeArguments,
) :
    DModuleViewModel<SubscriptionChangeStateInterface>(
        SubscriptionChangeDefaultState(),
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
                AnalyticsBottomSheet.subscriptionChange,
            ),
    ) {

    val descriptionKey: L10NKey
        get() =
            when (arguments.source) {
                SubscriptionSource.apple -> L10NKey.subscriptionChangeAppleDescription
                SubscriptionSource.robokassa,
                null -> L10NKey.subscriptionChangeDescription
            }

    fun onTapBack() = coordinator.dismissSheet()

    fun onTapConfirm() {
        if (router.state.value.sheetEntry?.route?.type != SheetType.subscriptionChange) return
        onTapBack()
        coordinator.screen(
            ScreenType.subscriptionPaywall,
        )
    }
}
