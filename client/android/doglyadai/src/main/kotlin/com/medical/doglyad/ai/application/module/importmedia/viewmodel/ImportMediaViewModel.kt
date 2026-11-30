package com.medical.doglyad.ai.module.importmedia

import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*

class ImportMediaViewModel
constructor(
    container: DependencyContainer,
    router: DRouter,
    val arguments: ImportMediaArguments,
    getSubscriptionStatus: () -> SubscriptionStatus?,
    observeSubscriptionStatus:
        () -> kotlinx.coroutines.flow.Flow<
                SubscriptionStatus?
            >,
    onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
    getSettingsAI: () -> SettingsAI,
    onRefreshSubscriptionStatus: suspend () -> Unit,
) :
    DModuleViewModel<ImportMediaStateInterface>(
        ImportMediaDefaultState(),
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
                AnalyticsBottomSheet.importMedia,
            ),
    ) {
    private var actionAfterDismiss: (() -> Unit)? = null

    override fun onDisappear() {
        super.onDisappear()
        val action = actionAfterDismiss
        actionAfterDismiss = null
        action?.invoke()
    }

    fun onTapBack() = coordinator.dismissSheet()

    fun onTapCamera() {
        actionAfterDismiss = arguments.onTapCamera
        coordinator.dismissSheet()
    }

    fun onTapGallery() {
        actionAfterDismiss = arguments.onTapGallery
        coordinator.dismissSheet()
    }
}
