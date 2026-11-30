package com.medical.doglyad.ai.module.templatedelete

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import kotlinx.coroutines.*

class TemplateDeleteViewModel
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
    private val arguments: TemplateDeleteArguments,
) :
    DModuleViewModel<TemplateDeleteStateInterface>(
        TemplateDeleteDefaultState(),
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
                AnalyticsBottomSheet.templateDelete,
            ),
    ) {
    fun onTapBack() = coordinator.dismissSheet()

    fun onTapConfirm() {
        if (isPreviewSnapshot) return
        analytics.buttonTapped(
            AnalyticsButton.templateDeleteConfirm,
        )
        coordinator.dismissSheet()
        arguments.onConfirm()
    }
}
