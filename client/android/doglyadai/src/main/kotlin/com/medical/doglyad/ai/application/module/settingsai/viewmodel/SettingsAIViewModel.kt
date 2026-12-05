package com.medical.doglyad.ai.module.settingsai

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class SettingsAIViewModel
constructor(
    container: DependencyContainer,
    private val getInitialNeuralModel:
        () -> UltrasoundExaminationNeuralModel,
    private val getInitialIsMarkdown: () -> Boolean,
    private val getInitialTemperature: () -> Double,
    private val getInitialMaxTokens: () -> Int,
    private val messager: DMessager,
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
    private val onNeuralModelSelected:
        suspend (UltrasoundExaminationNeuralModel) -> Unit,
    private val onSettingsSaved:
        suspend (
            TranscriberType, TranscriptParserType, Boolean, Double?, Int?,
        ) -> Unit,
    private val isLocalParserAvailable: suspend () -> Boolean =
        container.examinationNeuralModelFactory::
            isGeminiNanoAvailable,
) :
    DModuleViewModel<SettingsAIStateInterface>(
        SettingsAIInitialState(),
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
                AnalyticsScreen.settingsAI,
            ),
    ),
    DTextFieldFocusValidatingInterface<SettingsAIFocus> {
    var focus by
        mutableStateOf<SettingsAIFocus?>(
            null,
        )
        private set

    var transcriberType by
        mutableStateOf(
            getSettingsAI().transcriberType,
        )
    var transcriptParserType by
        mutableStateOf(
            getSettingsAI().transcriptParserType,
        )
    var neuralModel by
        mutableStateOf(
            getInitialNeuralModel(),
        )
        private set

    var isMarkdown by
        mutableStateOf(
            getInitialIsMarkdown(),
        )
        private set

    private val limits = container.applicationConfig.settingsAI
    val temperatureTextController =
        DTextFieldController(
            formatters =
                listOf(
                    DTextFieldDecimalFormatter(),
                    DTextFieldMaxLengthFormatter(
                        limits.temperatureMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldDoubleRangeValidator(
                        0.0..2.0,
                        l10n[
                            L10NKey
                                .errorInvalidSettingsAITemperatureDescription],
                    ),
                    DTextFieldLengthValidator(
                        0..limits.temperatureMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    limits.temperatureMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )
    val maxTokensTextController =
        DTextFieldController(
            formatters =
                listOf(
                    DTextFieldIntegerFormatter(),
                    DTextFieldMaxLengthFormatter(
                        limits.maxTokensMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldIntRangeValidator(
                        1..4096,
                        l10n[
                            L10NKey
                                .errorInvalidSettingsAIMaxTokensDescription],
                    ),
                    DTextFieldLengthValidator(
                        0..limits.maxTokensMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    limits.maxTokensMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )

    init {
        temperatureTextController.restoreText(
            getInitialTemperature().toString(),
        )
        maxTokensTextController.restoreText(
            getInitialMaxTokens().toString(),
        )
    }

    val isReportGenerationSettingsEnabled: Boolean
        get() =
            isFullAccess ||
                subscriptionStatus?.type?.let {
                    container.applicationConfig.entitlements[it]?.settingsAI ==
                        SubscriptionFeatureAvailability.available
                } == true

    val isTranscriptParserSelectionEnabled: Boolean
        get() = transcriberType != TranscriberType.tOne

    val effectiveTranscriptParserType: TranscriptParserType
        get() =
            if (isTranscriptParserSelectionEnabled) transcriptParserType
            else TranscriptParserType.server

    val reportGenerationSettingsAvailability: SubscriptionFeatureAvailability
        get() =
            if (isReportGenerationSettingsEnabled) SubscriptionFeatureAvailability.available
            else SubscriptionFeatureAvailability.offered

    override val focusList: List<DTextFieldFocusValidationItem<SettingsAIFocus>>
        get() =
            if (isReportGenerationSettingsEnabled)
                listOf(
                    DTextFieldFocusValidationItem(
                        SettingsAIFocus.temperature,
                        temperatureTextController,
                    ),
                    DTextFieldFocusValidationItem(
                        SettingsAIFocus.length,
                        maxTokensTextController,
                    ),
                )
            else emptyList()

    val isPreviousFieldFocusable: Boolean
        get() = focus == SettingsAIFocus.length

    val isNextFieldFocusable: Boolean
        get() = focus == SettingsAIFocus.temperature

    override fun onSubscriptionChanged(
        status: SubscriptionStatus?,
    ) {
        super.onSubscriptionChanged(
            status,
        )
        if (!isReportGenerationSettingsEnabled) unfocus()
    }

    fun onTapTranscriber() {
        unfocus()
        coordinator.sheet(
            SheetType.selectTranscriber,
            com.medical.doglyad.ai.module.selecttranscriber
                .SelectTranscriberArguments(
                    transcriberType,
                ) {
                    transcriberType = it
                },
        )
    }

    fun onTapTranscriptParser() {
        if (!isTranscriptParserSelectionEnabled) return
        unfocus()
        coordinator.sheet(
            SheetType.selectTranscriptParser,
            com.medical.doglyad.ai.module.selecttranscriptparser
                .SelectTranscriptParserArguments(
                    transcriptParserType,
                ) {
                    transcriptParserType = it
                },
        )
    }

    fun onTapNeuralModelSelection() {
        unfocus()
        analytics.buttonTapped(
            AnalyticsButton.settingsAINeuralModelSelection,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.modelId to
                        AnalyticsValue.String(
                            neuralModel.id,
                        ),
                ),
            ),
        )
        coordinator.sheet(
            SheetType.selectNeuralModel,
            com.medical.doglyad.ai.module.selectneuralmodel
                .SelectNeuralModelArguments(
                    currentValue = neuralModel,
                ) { model ->
                    if (neuralModel != model) {
                        onNeuralModelSelected(
                            model,
                        )
                        currentCoroutineContext().ensureActive()
                        animate { neuralModel = model }
                    }
                },
        )
    }

    fun onFocusChanged(
        newFocus: SettingsAIFocus?,
    ) {
        focus = if (isReportGenerationSettingsEnabled) newFocus else null
    }

    fun unfocus() {
        focus = null
    }

    fun onTapToolbarUp() {
        when (focus) {
            SettingsAIFocus.temperature,
            null -> Unit
            SettingsAIFocus.length -> focus = SettingsAIFocus.temperature
        }
    }

    fun onTapToolbarDown() {
        when (focus) {
            SettingsAIFocus.temperature -> focus = SettingsAIFocus.length
            SettingsAIFocus.length,
            null -> Unit
        }
    }

    fun toggleIsMarkdown() {
        if (!isReportGenerationSettingsEnabled) return
        analytics.buttonTapped(
            AnalyticsButton.settingsAIMarkdown,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.result to
                        AnalyticsValue.Bool(
                            !isMarkdown,
                        ),
                ),
            ),
        )
        isMarkdown = !isMarkdown
    }

    fun onSubmit() {
        analytics.buttonTapped(
            AnalyticsButton.settingsAISubmit,
        )
        when (focus) {
            SettingsAIFocus.temperature -> focus = SettingsAIFocus.length
            SettingsAIFocus.length,
            null -> focus = null
        }
    }

    fun onTapBack() {
        analytics.buttonTapped(
            AnalyticsButton.settingsAIBack,
        )
        cancelOperationTask()
        coordinator.pop()
    }

    fun onTapSave() {
        analytics.buttonTapped(
            AnalyticsButton.settingsAISave,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.result to
                        AnalyticsValue.Bool(
                            isMarkdown,
                        ),
                ),
            ),
        )
        if (operationTask != null) return
        firstInvalidFocus()?.let {
            focus = it
            return
        }
        unfocus()
        val markdown = if (isReportGenerationSettingsEnabled) isMarkdown else getInitialIsMarkdown()
        val temperature =
            if (isReportGenerationSettingsEnabled) temperatureTextController.value?.toDoubleOrNull()
            else getInitialTemperature()
        val maxTokens =
            if (isReportGenerationSettingsEnabled) maxTokensTextController.value?.toIntOrNull()
            else getInitialMaxTokens()
        val transcriber = transcriberType
        val parser = transcriptParserType
        val effectiveParser = effectiveTranscriptParserType
        performLocalOperation(
            execute = {
                if (effectiveParser == TranscriptParserType.geminiNano && !isLocalParserAvailable())
                    false
                else {
                    currentCoroutineContext().ensureActive()
                    onSettingsSaved(
                        transcriber,
                        parser,
                        markdown,
                        temperature,
                        maxTokens,
                    )
                    true
                }
            },
            onSuccess = { isSaved ->
                if (!isSaved) {
                    if (transcriberType == transcriber && transcriptParserType == parser)
                        onTapTranscriptParser()
                } else {
                    messager.show(
                        DMessageType.success,
                        l10n[
                            L10NKey
                                .settingsAISavedSuccessMessageTitle],
                        l10n[
                            L10NKey
                                .settingsAISavedSuccessMessageDescription],
                    )
                    if (
                        transcriberType == transcriber &&
                            transcriptParserType == parser &&
                            (!isReportGenerationSettingsEnabled ||
                                (isMarkdown == markdown &&
                                    temperatureTextController.value?.toDoubleOrNull() ==
                                        temperature &&
                                    maxTokensTextController.value?.toIntOrNull() == maxTokens))
                    )
                        coordinator.pop()
                }
            },
            onFailure = { error ->
                emit(
                    SettingsAIErrorState(
                        error,
                    ),
                )
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }
}
