package com.medical.doglyad.ai.module.selectneuralmodel

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*

class SelectNeuralModelViewModel
constructor(
    container: DependencyContainer,
    private val messager: DMessager,
    router: DRouter,
    private val arguments: SelectNeuralModelArguments,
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
    DModuleViewModel<SelectNeuralModelInitialState>(
        SelectNeuralModelInitialState(
            arguments.currentValue,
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
            AnalyticsRouteDestination.BottomSheet(
                AnalyticsBottomSheet.selectNeuralModel,
            ),
        analyticsParameters =
            AnalyticsParameters.neuralModelSelection(
                arguments.currentValue?.id,
            ),
    ) {
    val models = container.ultrasoundExaminationNeuralModels

    fun isSelected(
        model: UltrasoundExaminationNeuralModel,
    ): Boolean = state.value.currentValue == model

    fun isProBadgeVisible(
        model: UltrasoundExaminationNeuralModel,
    ): Boolean =
        when (model.entitlement) {
            SubscriptionType.base -> false
            SubscriptionType.pro ->
                (container.applicationConfig.subscriptionMode.tier ?: subscriptionStatus?.type) !=
                    SubscriptionType.pro
        }

    fun isComingSoonBadgeVisible(
        model: UltrasoundExaminationNeuralModel,
    ): Boolean =
        when (model.accessibility) {
            UltrasoundExaminationNeuralModelAccessibility.available,
            UltrasoundExaminationNeuralModelAccessibility.unavailable -> false
            UltrasoundExaminationNeuralModelAccessibility.comingSoon -> true
        }

    fun isSelectionEnabled(
        model: UltrasoundExaminationNeuralModel,
    ): Boolean =
        when (model.accessibility) {
            UltrasoundExaminationNeuralModelAccessibility.available -> true
            UltrasoundExaminationNeuralModelAccessibility.comingSoon,
            UltrasoundExaminationNeuralModelAccessibility.unavailable -> false
        }

    fun onTapBack() {
        cancelOperationTask()
        coordinator.dismissSheet()
    }

    fun onModelTap(
        model: UltrasoundExaminationNeuralModel,
    ) {
        analytics.buttonTapped(
            AnalyticsButton.selectNeuralModel,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.modelId to
                        AnalyticsValue.String(
                            model.id,
                        ),
                ),
            ),
        )
        performLocalOperation(
            execute = {
                coordinator.selectNeuralModel(
                    model,
                ) { selected ->
                    arguments.onSelected(
                        selected,
                    )
                    currentCoroutineContext().ensureActive()
                    emit(
                        state.value.copy(
                            currentValue = selected,
                        ),
                    )
                }
            },
            onSuccess = {},
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }
}
