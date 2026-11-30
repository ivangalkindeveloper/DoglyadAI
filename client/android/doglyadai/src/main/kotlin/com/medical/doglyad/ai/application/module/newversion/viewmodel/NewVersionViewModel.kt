package com.medical.doglyad.ai.module.newversion

import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.utility.store.StoreFactory
import com.medical.doglyad.ai.utility.store.StoreType

class NewVersionViewModel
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
    private val openURL: (String) -> Unit,
    private val storeFactory: StoreFactory,
) :
    DModuleViewModel<NewVersionStateInterface>(
        NewVersionDefaultState(
            storeFactory.make(),
        ),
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
                AnalyticsScreen.newVersion,
            ),
    ) {
    fun onTapUpdate(
        store: StoreType? = null,
    ) {
        val destination = store ?: storeFactory.make()
        if (destination == null) {
            emit(
                (state.value as NewVersionDefaultState).copy(
                    store = null,
                ),
            )
            return
        }
        analytics.buttonTapped(
            AnalyticsButton.newVersionUpdate,
        )
        openURL(
            destination.updateUrl(
                container.applicationConfig.update,
            ),
        )
    }
}
