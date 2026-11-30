package com.medical.doglyad.ai.module.selecttranscriptparser

import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.domain.TranscriptParserType
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import kotlinx.coroutines.*

class SelectTranscriptParserViewModel
constructor(
    container: DependencyContainer,
    router: DRouter,
    private val arguments: SelectTranscriptParserArguments,
    private val messager: DMessager,
    getSubscriptionStatus: () -> SubscriptionStatus?,
    observeSubscriptionStatus:
        () -> kotlinx.coroutines.flow.Flow<
                SubscriptionStatus?
            >,
    onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
    getSettingsAI: () -> SettingsAI,
    onRefreshSubscriptionStatus: suspend () -> Unit,
    private val getGeminiNanoAvailability: suspend () -> Boolean =
        container.examinationNeuralModelFactory::
            isGeminiNanoAvailable,
) :
    DModuleViewModel<SelectTranscriptParserDefaultState>(
        SelectTranscriptParserDefaultState(),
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
                AnalyticsBottomSheet.selectTranscriptParser,
            ),
    ) {
    val options = TranscriptParserType.entries
    val currentValue = arguments.currentValue
    private var availabilityObservation: Job? = null

    override fun onInit() = observeAvailability()

    override fun onReappear() = observeAvailability()

    override fun onDisappear() {
        super.onDisappear()
        availabilityObservation?.cancel()
        availabilityObservation = null
    }

    fun onApplicationDidBecomeActive() = observeAvailability()

    fun onTapBack() {
        cancelOperationTask()
        availabilityObservation?.cancel()
        availabilityObservation = null
        coordinator.dismissSheet()
    }

    fun isSelectionEnabled(
        type: TranscriptParserType,
    ): Boolean =
        when (type) {
            TranscriptParserType.geminiNano -> state.value.isGeminiNanoAvailable
            TranscriptParserType.server -> true
        }

    fun onSelect(
        type: TranscriptParserType,
    ) {
        if (isPreviewSnapshot) return
        performLocalOperation(
            execute = {
                if (type == TranscriptParserType.geminiNano) {
                    availabilityObservation?.cancel()
                    availabilityObservation = null
                    refreshAvailability()
                }
                if (
                    !isSelectionEnabled(
                        type,
                    )
                )
                    return@performLocalOperation false
                currentCoroutineContext().ensureActive()
                analytics.buttonTapped(
                    AnalyticsButton.selectTranscriptParser,
                )
                arguments.onSelected(
                    type,
                )
                true
            },
            onSuccess = { isSelected ->
                if (isSelected) onTapBack()
            },
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    private fun observeAvailability() {
        availabilityObservation?.cancel()
        availabilityObservation = viewModelScope.launch { refreshAvailability() }
    }

    private suspend fun refreshAvailability() {
        val isAvailable =
            try {
                getGeminiNanoAvailability()
            } catch (
            error: CancellationException,
            ) {
                throw error
            } catch (
            _: Exception,
            ) {
                false
            }
        currentCoroutineContext().ensureActive()
        emit(
            state.value.copy(
                isGeminiNanoAvailable = isAvailable,
            ),
        )
    }
}
