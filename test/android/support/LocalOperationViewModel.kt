package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*

class LocalOperationViewModel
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
            com.medical.doglyad.ai.application.analytics.AnalyticsRouteDestination
                .Screen(
                    com.medical.doglyad.ai.application.analytics.AnalyticsScreen
                        .workSettings,
                ),
    ) {
    val results = mutableListOf<String>()
    val failures = mutableListOf<Throwable>()

    fun save(
        onSuccess: (String) -> Unit = {},
        execute: suspend () -> String,
    ) {
        performLocalOperation(
            execute,
            {
                results.add(
                    it,
                )
                onSuccess(
                    it,
                )
            },
            {
                failures.add(
                    it,
                )
            },
        )
    }
}
