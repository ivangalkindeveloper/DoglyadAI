package com.medical.doglyad.ai.module.scanspeech

import android.content.Context
import androidx.compose.runtime.*
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.neuralmodel.*
import com.medical.doglyad.ai.speech.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DMessager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class ScanSpeechViewModel
constructor(
    container: DependencyContainer,
    speechController: DSpeechControllerInterface? = null,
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
    private val messager: DMessager,
    private val context: Context,
    private val arguments: ScanSpeechArguments,
) :
    DModuleViewModel<ScanSpeechStateInterface>(
        ScanSpeechModelLoadingState(
            DSpeechModelPreparationStatus.Checking,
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
                AnalyticsBottomSheet.scanSpeech,
            ),
    ) {
    val transcriptTextController =
        DTextFieldController(
            formatters =
                listOf(
                    DTextFieldMaxLengthFormatter(
                        container.applicationConfig.scanSpeech
                            .transcriptMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.scanSpeech
                                .transcriptMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.scanSpeech.transcriptMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )
    var originalTranscript: DSpeechTranscript? = null
        private set

    var speechController by
        mutableStateOf(
            speechController,
        )
        private set

    private var automaticFieldIds by
        mutableStateOf(
            emptySet<DNeuralUltrasoundVoiceFieldId>(),
        )
        private set

    private var speechCancellable: Job? = null
    private var prewarmTask: Job? = null
    private var audioParseResponse: UltrasoundAudioParseResponse? = null

    val textForParsing: String?
        get() {
            val original = originalTranscript ?: return null
            val text = transcriptTextController.text.takeIf { it.isNotBlank() } ?: return null
            return when (original.completion) {
                DSpeechCompletion.cancelled -> null
                DSpeechCompletion.finished,
                DSpeechCompletion.timedOut,
                DSpeechCompletion.interrupted,
                DSpeechCompletion.failed -> text
            }
        }

    val transcriptStatusDescription: String
        get() =
            l10n[
                when (originalTranscript?.completion ?: DSpeechCompletion.finished) {
                    DSpeechCompletion.finished -> L10NKey.scanSpeechReviewFinishedDescription
                    DSpeechCompletion.timedOut -> L10NKey.scanSpeechReviewTimedOutDescription
                    DSpeechCompletion.interrupted -> L10NKey.scanSpeechReviewInterruptedDescription
                    DSpeechCompletion.failed -> L10NKey.scanSpeechReviewFailedDescription
                    DSpeechCompletion.cancelled -> L10NKey.scanSpeechReviewCancelledDescription
                }]

    val proposalInstructions: String
        get() =
            l10n[
                if (automaticFieldIds.isEmpty()) L10NKey.scanSpeechProposalInstructionsDescription
                else L10NKey.scanSpeechProposalInstructionsWithAutomaticDescription]

    private val isGeminiNano: Boolean
        get() {
            val settings = getSettingsAI()
            if (settings.transcriberType == TranscriberType.tOne) return false
            return when (settings.transcriptParserType) {
                TranscriptParserType.geminiNano -> true
                TranscriptParserType.server -> false
            }
        }

    fun configureTranscriptPreview(
        transcript: DSpeechTranscript,
        state: ScanSpeechStateInterface,
    ) {
        check(
            com.medical.doglyad.ai.BuildConfig.DEBUG,
        )
        originalTranscript = transcript
        transcriptTextController.restoreText(
            transcript.correctedText,
        )
        automaticFieldIds =
            when (state) {
                is ScanSpeechReviewProposalState ->
                    state.proposal.proposals.map { it.id }.toSet() -
                        state.reviewProposals.map { it.id }.toSet()
                else -> emptySet()
            }
        preparePreview(
            state,
        )
    }

    override fun onInit() {
        val controller = speechController
        if (controller != null) {
            observeSpeechController()
            controller.prepareModel()
            refreshSpeechState()
            return
        }
        if (operationTask?.isActive == true) return
        emit(
            ScanSpeechModelLoadingState(
                DSpeechModelPreparationStatus.Checking,
            ),
        )

        val loading = state.value
        operationTask =
            viewModelScope.launch {
                try {
                    val created =
                        DSpeechFactory.make(
                            context,
                            getSettingsAI()
                                .transcriberType
                                .speechEngine,
                            l10n.locale,
                            arguments.examinationType
                                .contextualStrings,
                            l10n.voice.speech,
                            ::parseAudio,
                        )
                    if (!isActive || state.value !== loading) {
                        created.cancel()
                        return@launch
                    }
                    speechController = created
                    observeSpeechController()
                    created.prepareModel()
                    refreshSpeechState()
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                _: Exception,
                ) {
                    if (isActive && state.value === loading) {
                        emit(
                            ScanSpeechModelPreparationErrorState(),
                        )
                        showError()
                    }
                }
            }
    }

    override fun onReappear() {
        if (speechController == null) onInit()
        else {
            observeSpeechController()
            refreshSpeechState()
        }
    }

    override fun onDisappear() {
        super.onDisappear()
        cancelSpeech()
    }

    fun onApplicationDidEnterBackground() {
        speechController?.onInterrupted()
    }

    fun onTapBack() {
        analytics.buttonTapped(
            AnalyticsButton.speechBack,
        )
        if (automaticFieldIds.isEmpty())
            analytics.actionCompleted(
                AnalyticsAction.voiceFlowCancelled,
            )
        cancelSpeech()
        coordinator.dismissSheet()
    }

    fun onTapRetryModelPreparation() {
        val controller = speechController
        if (controller == null) onInit()
        else {
            controller.prepareModel()
            refreshSpeechState()
        }
    }

    fun onPermissionDenied() {
        messager.show(
            DMessageType.error,
            l10n[L10NKey.permissionSpeechTitle],
            l10n[L10NKey.permissionSpeechDescription],
        )
    }

    fun onTapSpeech() {
        val controller = speechController ?: return
        when (state.value) {
            is ScanSpeechReadyState -> {
                audioParseResponse = null
                analytics.buttonTapped(
                    AnalyticsButton.speechToggle,
                    AnalyticsParameters.speechToggle(
                        controller.recordingStatus.value,
                    ),
                )
                controller.start()
                prewarm()
                refreshSpeechState()
            }
            is ScanSpeechRecordingState -> {
                analytics.buttonTapped(
                    AnalyticsButton.speechToggle,
                    AnalyticsParameters.speechToggle(
                        controller.recordingStatus.value,
                    ),
                )
                stopSpeech()
            }
            else -> Unit
        }
    }

    fun onTapRecordAgain() {
        when (state.value) {
            is ScanSpeechReviewTranscriptState,
            is ScanSpeechTranscriptionErrorState -> Unit
            else -> return
        }
        val controller = speechController ?: return
        audioParseResponse = null
        controller.start()
        when (controller.recordingStatus.value) {
            DSpeechRecordingStatus.preparing,
            DSpeechRecordingStatus.recording,
            DSpeechRecordingStatus.transcribing -> {
                emit(
                    ScanSpeechReadyState(),
                )
                prewarm()
                refreshSpeechState()
            }
            DSpeechRecordingStatus.stopped -> Unit
        }
    }

    fun onTapRetryTranscription() {
        when (state.value) {
            is ScanSpeechTranscriptionErrorState -> stopSpeech()
            else -> Unit
        }
    }

    fun onTapContinue() {
        when (state.value) {
            is ScanSpeechReviewTranscriptState -> Unit
            else -> return
        }
        if (!transcriptTextController.validate()) return
        val text = textForParsing ?: return
        if (text != originalTranscript?.correctedText)
            analytics.actionCompleted(
                AnalyticsAction.voiceTranscriptEdited,
            )
        val parsing =
            ScanSpeechReviewParsingLoadingState(
                text,
            )
        emit(
            parsing,
        )
        parseProposals(
            parsing,
            text,
        )
    }

    fun onTapProposal(
        id: DNeuralUltrasoundVoiceFieldId,
    ) {
        val current = state.value as? ScanSpeechReviewProposalState ?: return
        emit(
            current.copy(
                selectedFieldIds =
                    if (id in current.selectedFieldIds) current.selectedFieldIds - id
                    else current.selectedFieldIds + id,
            ),
        )
    }

    fun onTapBackToTranscript() {
        when (state.value) {
            is ScanSpeechReviewProposalState -> showTranscriptReview()
            else -> Unit
        }
    }

    fun onTapApplySelected() {
        val current = state.value as? ScanSpeechReviewProposalState ?: return
        if (current.selectedFieldIds.isEmpty()) return
        val selected = current.reviewProposals.filter { it.id in current.selectedFieldIds }
        if (
            arguments.onConfirm?.invoke(
                selected,
            ) != true
        ) {
            showError()
            return
        }
        analytics.actionCompleted(
            AnalyticsAction.voiceProposalApplied,
            AnalyticsParameters.voiceProposalApplied(
                selected,
                AnalyticsVoiceProposalSource.reviewed,
            ),
        )
        cancelSpeech()
        coordinator.dismissSheet()
    }

    fun fieldTitle(
        id: DNeuralUltrasoundVoiceFieldId,
    ): String =
        l10n[
            when (id) {
                DNeuralUltrasoundVoiceFieldId.examinationNumber ->
                    L10NKey.scanExaminationNumberLabel
                DNeuralUltrasoundVoiceFieldId.patientName -> L10NKey.scanPatientNameLabel
                DNeuralUltrasoundVoiceFieldId.patientGender -> L10NKey.scanPatientGenderLabel
                DNeuralUltrasoundVoiceFieldId.patientDateOfBirth ->
                    L10NKey.scanPatientDateOfBirthLabel
                DNeuralUltrasoundVoiceFieldId.patientHeightCM -> L10NKey.scanPatientHeightCMLabel
                DNeuralUltrasoundVoiceFieldId.patientWeightKG -> L10NKey.scanPatientWeightKGLabel
                DNeuralUltrasoundVoiceFieldId.patientComplaints ->
                    L10NKey.scanPatientComplaintsLabel
                DNeuralUltrasoundVoiceFieldId.examinationDescription ->
                    L10NKey.scanExaminationDescriptionLabel
                DNeuralUltrasoundVoiceFieldId.isPatientPreparedForExamination ->
                    L10NKey.scanPatientPreparedForExaminationLabel
            }]

    fun warningText(
        warning: DNeuralVoiceProposalWarning,
    ): String =
        l10n[
            when (warning) {
                DNeuralVoiceProposalWarning.ambiguousDictation ->
                    L10NKey.scanSpeechProposalWarningAmbiguousDescription
                DNeuralVoiceProposalWarning.sideMismatch ->
                    L10NKey.scanSpeechProposalWarningSideDescription
                DNeuralVoiceProposalWarning.negationMismatch ->
                    L10NKey.scanSpeechProposalWarningNegationDescription
                DNeuralVoiceProposalWarning.numberMismatch ->
                    L10NKey.scanSpeechProposalWarningNumberDescription
                DNeuralVoiceProposalWarning.unitMismatch ->
                    L10NKey.scanSpeechProposalWarningUnitDescription
                DNeuralVoiceProposalWarning.dateUnverified ->
                    L10NKey.scanSpeechProposalWarningDateDescription
                DNeuralVoiceProposalWarning.genderUnverified ->
                    L10NKey.scanSpeechProposalWarningGenderDescription
                DNeuralVoiceProposalWarning.identifierMismatch ->
                    L10NKey.scanSpeechProposalWarningIdentifierDescription
                DNeuralVoiceProposalWarning.textChanged ->
                    L10NKey.scanSpeechProposalWarningTextChangedDescription
            }]

    fun proposedValue(
        value: DNeuralVoiceFieldValue,
    ): String =
        when (value) {
            is DNeuralVoiceFieldValue.Boolean ->
                l10n[
                    if (value.value) L10NKey.scanPatientPreparedLabel
                    else L10NKey.scanPatientUnpreparedLabel]
            is DNeuralVoiceFieldValue.Text -> value.value
            is DNeuralVoiceFieldValue.Gender ->
                l10n[
                    when (value.value) {
                        DNeuralVoiceGender.male -> L10NKey.scanGenderMaleLabel
                        DNeuralVoiceGender.female -> L10NKey.scanGenderFemaleLabel
                    }]
            is DNeuralVoiceFieldValue.Date ->
                value.value.format(
                    java.time.format.DateTimeFormatter
                        .ofLocalizedDate(
                            java.time.format.FormatStyle
                                .MEDIUM,
                        )
                        .withLocale(
                            l10n.locale,
                        ),
                )
            is DNeuralVoiceFieldValue.Number -> value.value.toString()
        }

    suspend fun parseAudio(
        audio: ByteArray,
    ): String {
        currentCoroutineContext().ensureActive()
        val model = getSettingsAI().selectedNeuralModelId ?: throw DNeuralModelError.unavailable
        val response =
            container.ultrasoundReportRepository.parseAudio(
                audio,
                model,
                arguments.examinationType.id,
            )
        currentCoroutineContext().ensureActive()
        audioParseResponse = response
        return response.transcript
    }

    private fun cancelSpeech() {
        cancelOperationTask()
        prewarmTask?.cancel()
        prewarmTask = null
        speechCancellable?.cancel()
        speechCancellable = null
        speechController?.cancel()
        audioParseResponse = null
    }

    private fun prewarm() {
        prewarmTask?.cancel()
        prewarmTask =
            viewModelScope.launch {
                container.examinationNeuralModelFactory
                    .prewarm(
                        isGeminiNano,
                    )
            }
    }

    private fun observeSpeechController() {
        speechCancellable?.cancel()
        val controller = speechController ?: return
        speechCancellable =
            viewModelScope
                .launch(
                    start = CoroutineStart.LAZY,
                ) {
                    combine(
                            controller.recordingStatus,
                            controller.lastTranscript,
                            controller.modelPreparationStatus,
                        ) { _, _, _ ->
                            Unit
                        }
                        .collect {
                            if (isActive && speechController === controller) refreshSpeechState()
                        }
                }
                .also { it.start() }
    }

    private fun refreshSpeechState() {
        if (speechCancellable == null) return
        when (val current = state.value) {
            is ScanSpeechTranscriptionLoadingState -> if (current.parsedText != null) return
            is ScanSpeechTranscriptionErrorState,
            is ScanSpeechReviewTranscriptState,
            is ScanSpeechReviewParsingLoadingState,
            is ScanSpeechReviewProposalState -> return
            else -> Unit
        }
        val controller = speechController ?: return
        val next =
            when (val preparation = controller.modelPreparationStatus.value) {
                DSpeechModelPreparationStatus.Checking,
                is DSpeechModelPreparationStatus.Downloading,
                DSpeechModelPreparationStatus.Loading ->
                    ScanSpeechModelLoadingState(
                        preparation,
                    )
                DSpeechModelPreparationStatus.Failed -> {
                    if (state.value !is ScanSpeechModelPreparationErrorState) showError()
                    ScanSpeechModelPreparationErrorState()
                }
                DSpeechModelPreparationStatus.Ready ->
                    when (controller.recordingStatus.value) {
                        DSpeechRecordingStatus.preparing ->
                            ScanSpeechRecordingPreparationLoadingState()
                        DSpeechRecordingStatus.recording -> ScanSpeechRecordingState()
                        DSpeechRecordingStatus.transcribing -> ScanSpeechTranscriptionLoadingState()
                        DSpeechRecordingStatus.stopped -> {
                            controller.lastTranscript.value?.let {
                                processTranscript(
                                    it,
                                )
                                return
                            }
                            ScanSpeechReadyState()
                        }
                    }
            }
        emit(
            next,
        )
    }

    private fun stopSpeech() {
        val controller = speechController ?: return
        if (operationTask?.isActive == true) return
        emit(
            ScanSpeechTranscriptionLoadingState(),
        )
        operationTask =
            viewModelScope.launch {
                val transcript = controller.stop()
                if (!isActive || speechCancellable == null || speechController !== controller)
                    return@launch
                when (val current = state.value) {
                    is ScanSpeechTranscriptionLoadingState ->
                        if (current.parsedText != null) return@launch
                    is ScanSpeechTranscriptionErrorState,
                    is ScanSpeechReviewTranscriptState,
                    is ScanSpeechReviewParsingLoadingState,
                    is ScanSpeechReviewProposalState -> return@launch
                    else -> Unit
                }
                if (transcript == null)
                    emit(
                        ScanSpeechReadyState(),
                    )
                else
                    processTranscript(
                        transcript,
                    )
            }
    }

    private fun processTranscript(
        original: DSpeechTranscript,
    ) {
        if (original.completion == DSpeechCompletion.failed) {
            if (speechController?.isTranscriptionRetryAvailable == true) {
                emit(
                    ScanSpeechTranscriptionErrorState(),
                )
                showError(
                    L10NKey
                        .scanSpeechTranscriptionFailedDescription,
                )
                return
            }
            showError()
        }
        originalTranscript = original
        transcriptTextController.restoreText(
            original.correctedText,
        )
        if (!original.isReadyForParsing || !transcriptTextController.validate()) {
            showTranscriptReview()
            return
        }
        val parsing =
            ScanSpeechTranscriptionLoadingState(
                transcriptTextController.text,
            )
        emit(
            parsing,
        )
        parseProposals(
            parsing,
            checkNotNull(
                parsing.parsedText,
            ),
        )
    }

    private fun showTranscriptReview() {
        emit(
            ScanSpeechReviewTranscriptState(),
        )
        analytics.actionCompleted(
            AnalyticsAction.voiceDictationReviewed,
            AnalyticsParameters.dictationReviewed(
                originalTranscript?.completion
                    ?: DSpeechCompletion.finished,
            ),
        )
    }

    private fun parseProposals(
        parsing: ScanSpeechStateInterface,
        parsedText: String,
    ) {
        val original = originalTranscript ?: return
        val started = java.time.Instant.now()
        val request =
            DNeuralUltrasoundDictationParseRequest(
                getSettingsAI().selectedNeuralModelId,
                parsedText,
                arguments.examinationType.id,
                arguments.examinationType.title,
                l10n.locale,
                DNeuralUltrasoundVoiceFieldId.entries,
                l10n.voice.dictation,
            )
        val audioResponse =
            audioParseResponse?.takeIf {
                original.engine == DSpeechEngine.tOne && it.transcript == parsedText
            }
        operationTask =
            viewModelScope.launch {
                try {
                    val proposal =
                        if (audioResponse != null)
                            DNeuralUltrasoundModelServer
                                .process(
                                    audioResponse.result,
                                    request,
                                )
                        else
                            container.examinationNeuralModelFactory
                                .model(
                                    isGeminiNano,
                                )
                                .parseProposals(
                                    request,
                                )
                    if (!isActive || state.value !== parsing) return@launch
                    val plan =
                        ScanSpeechConfidencePolicy.plan(
                            proposal,
                            original,
                            parsedText,
                            l10n.voice.dictation.pattern(
                                DNeuralUltrasoundDictationLocalizationKey
                                    .noComplaintsValue,
                            ),
                        )
                    if (plan.automatic.isNotEmpty()) {
                        if (
                            arguments.onConfirm?.invoke(
                                plan.automatic,
                            ) != true
                        ) {
                            showTranscriptReview()
                            showError()
                            return@launch
                        }
                        automaticFieldIds = automaticFieldIds + plan.automatic.map { it.id }
                        analytics.actionCompleted(
                            AnalyticsAction
                                .voiceProposalApplied,
                            AnalyticsParameters
                                .voiceProposalApplied(
                                    plan.automatic,
                                    AnalyticsVoiceProposalSource
                                        .automatic,
                                ),
                        )
                    }
                    analytics.actionCompleted(
                        AnalyticsAction
                            .voiceProposalsGenerated,
                        AnalyticsParameters
                            .voiceProposalsGenerated(
                                proposal,
                                started,
                            ),
                    )
                    when (plan.decision) {
                        ScanSpeechReviewDecision.complete -> {
                            cancelSpeech()
                            coordinator.dismissSheet()
                        }
                        ScanSpeechReviewDecision.reviewTranscript -> showTranscriptReview()
                        ScanSpeechReviewDecision.reviewProposals ->
                            emit(
                                ScanSpeechReviewProposalState(
                                    plan.proposal,
                                    plan.uncertain,
                                ),
                            )
                    }
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (isActive && state.value === parsing) {
                        onParsingFailed(
                            error,
                            parsing,
                        )
                    }
                }
            }
    }

    private fun showError(
        description: L10NKey =
            L10NKey.errorUnknownDescription,
    ) {
        messager.show(
            DMessageType.error,
            l10n[L10NKey.errorUnknownTitle],
            l10n[description],
        )
    }

    private fun onParsingFailed(
        error: Throwable,
        parsing: ScanSpeechStateInterface,
    ) {
        if (state.value !== parsing) return
        showTranscriptReview()
        showError()
    }
}
