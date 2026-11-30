package com.medical.doglyad.ai.module.selecttranscriber

import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.domain.TranscriberType
import com.medical.doglyad.ai.speech.DSpeechEngine
import com.medical.doglyad.ai.speech.DSpeechFactory
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import kotlinx.coroutines.*

class SelectTranscriberViewModel
constructor(
    container: DependencyContainer,
    router: DRouter,
    private val arguments: SelectTranscriberArguments,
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
    private val getAvailableAndroidEngine:
        suspend () -> DSpeechEngine?,
    private val getIsWhisperKitAvailable: () -> Boolean =
        DSpeechFactory::isWhisperKitAvailable,
) :
    DModuleViewModel<SelectTranscriberInitialState>(
        SelectTranscriberInitialState(
            buildList {
                if (getIsWhisperKitAvailable())
                    add(
                        TranscriberType.whisperKit,
                    )
                if (container.l10n.locale.language == "ru")
                    add(
                        TranscriberType.tOne,
                    )
            },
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
                AnalyticsBottomSheet.selectTranscriber,
            ),
    ) {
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

    fun onSelect(
        type: TranscriberType,
    ) {
        if (type !in state.value.options) return
        if (isPreviewSnapshot) return
        performLocalOperation(
            execute = {
                if (type == TranscriberType.whisperKit && !getIsWhisperKitAvailable()) {
                    emit(
                        state.value.copy(
                            options =
                                state.value.options.filterNot {
                                    it == TranscriberType.whisperKit
                                },
                        ),
                    )
                    return@performLocalOperation false
                }
                if (type == TranscriberType.speechRecognizer) {
                    availabilityObservation?.cancel()
                    availabilityObservation = null
                    refreshAvailability()
                }
                if (type !in state.value.options) return@performLocalOperation false
                currentCoroutineContext().ensureActive()
                analytics.buttonTapped(
                    AnalyticsButton.selectTranscriber,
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
        val engine =
            try {
                getAvailableAndroidEngine()
            } catch (
            error: CancellationException,
            ) {
                throw error
            } catch (
            _: Exception,
            ) {
                null
            }
        currentCoroutineContext().ensureActive()
        val options = buildList {
            if (getIsWhisperKitAvailable())
                add(
                    TranscriberType.whisperKit,
                )
            if (engine == DSpeechEngine.speechRecognizer)
                add(
                    TranscriberType.speechRecognizer,
                )
            if (l10n.locale.language == "ru")
                add(
                    TranscriberType.tOne,
                )
        }
        emit(
            state.value.copy(
                options = options,
            ),
        )
    }
}
