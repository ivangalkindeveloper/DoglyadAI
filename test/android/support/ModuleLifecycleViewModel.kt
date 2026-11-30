package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.domain.SubscriptionStatus

class ModuleLifecycleViewModel
constructor(
    container: DependencyContainer,
    router: DRouter,
    getSettingsAI: () -> SettingsAI,
    getSubscriptionStatus: () -> SubscriptionStatus?,
    observeSubscriptionStatus:
        () -> kotlinx.coroutines.flow.Flow<
                SubscriptionStatus?
            >,
    onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
    onRefreshSubscriptionStatus: suspend () -> Unit,
) :
    DModuleViewModel<String>(
        "editable",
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
                AnalyticsScreen.workSettings,
            ),
    ) {
    var initializationCount = 0
    var reappearanceCount = 0
    val observedStatuses = mutableListOf<SubscriptionStatus?>()

    override fun onInit() {
        initializationCount++
    }

    override fun onReappear() {
        reappearanceCount++
    }

    override fun onSubscriptionChanged(
        status: SubscriptionStatus?,
    ) {
        super.onSubscriptionChanged(
            status,
        )
        observedStatuses.add(
            status,
        )
    }
}
