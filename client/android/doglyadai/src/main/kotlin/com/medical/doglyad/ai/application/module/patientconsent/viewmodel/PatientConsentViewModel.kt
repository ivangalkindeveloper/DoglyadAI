package com.medical.doglyad.ai.module.patientconsent

import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError

class PatientConsentViewModel
constructor(
    private val messager: DMessager,
    container: DependencyContainer,
    router: DRouter,
    private val arguments: PatientConsentArguments,
    private val onSaved: suspend (Boolean) -> Unit,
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
    DModuleViewModel<PatientConsentStateInterface>(
        PatientConsentInitialState(),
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
                AnalyticsBottomSheet.patientConsent,
            ),
    ) {
    fun onTapBack() {
        cancelOperationTask()
        coordinator.dismissSheet()
    }

    fun onDoNotAskAgainChanged(
        isDoNotAskAgain: Boolean,
    ) {
        analytics.buttonTapped(
            AnalyticsButton.patientConsentPreference,
        )
        emit(
            state.value.copy(
                isDoNotAskAgain,
            ),
        )
    }

    fun onTapConfirm() {
        analytics.buttonTapped(
            AnalyticsButton.patientConsentConfirm,
        )
        val isDoNotAskAgain = state.value.isDoNotAskAgain
        performLocalOperation(
            execute = {
                onSaved(
                    !isDoNotAskAgain,
                )
            },
            onSuccess = {
                if (state.value.isDoNotAskAgain == isDoNotAskAgain) {
                    coordinator.dismissSheet()
                    arguments.onConfirm()
                }
            },
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }
}
