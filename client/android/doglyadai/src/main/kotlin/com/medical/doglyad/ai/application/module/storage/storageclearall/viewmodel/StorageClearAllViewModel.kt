package com.medical.doglyad.ai.module.storageclearall

import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*

class StorageClearAllViewModel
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
    private val arguments: StorageClearAllArguments,
) :
    DModuleViewModel<StorageClearAllStateInterface>(
        StorageClearAllDefaultState(),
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
                AnalyticsBottomSheet.storageClearAll,
            ),
    ) {
    val descriptionKey: L10NKey
        get() =
            if (isFullAccess) L10NKey.storageClearAllFullAccessWarningDescription
            else L10NKey.storageClearAllWarningDescription

    fun onTapBack() = coordinator.dismissSheet()

    fun onTapConfirm() {
        analytics.buttonTapped(
            AnalyticsButton.storageClearAllConfirm,
        )
        coordinator.dismissSheet()
        arguments.onConfirm?.invoke()
    }
}
