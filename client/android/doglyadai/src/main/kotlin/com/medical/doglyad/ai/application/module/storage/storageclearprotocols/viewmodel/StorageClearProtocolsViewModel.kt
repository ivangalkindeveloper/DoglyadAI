package com.medical.doglyad.ai.module.storageclearprotocols

import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*

class StorageClearProtocolsViewModel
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
    private val arguments: StorageClearProtocolsArguments,
) :
    DModuleViewModel<StorageClearProtocolsStateInterface>(
        StorageClearProtocolsDefaultState(),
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
                AnalyticsBottomSheet.storageClearProtocols,
            ),
    ) {
    fun onTapBack() = coordinator.dismissSheet()

    fun onTapConfirm() {
        analytics.buttonTapped(
            AnalyticsButton.storageClearProtocolsConfirm,
        )
        coordinator.dismissSheet()
        arguments.onConfirm?.invoke()
    }
}
