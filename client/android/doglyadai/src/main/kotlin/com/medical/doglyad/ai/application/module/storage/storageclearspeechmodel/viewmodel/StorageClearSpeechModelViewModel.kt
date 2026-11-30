package com.medical.doglyad.ai.module.storageclearspeechmodel

import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*

class StorageClearSpeechModelViewModel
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
    private val arguments: StorageClearSpeechModelArguments,
) :
    DModuleViewModel<StorageClearSpeechModelStateInterface>(
        StorageClearSpeechModelDefaultState(),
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
                AnalyticsBottomSheet.storageClearSpeechModel,
            ),
    ) {
    fun onTapBack() = coordinator.dismissSheet()

    fun onTapConfirm() {
        analytics.buttonTapped(
            AnalyticsButton.storageClearSpeechModelConfirm,
        )
        coordinator.dismissSheet()
        arguments.onConfirm?.invoke()
    }
}
