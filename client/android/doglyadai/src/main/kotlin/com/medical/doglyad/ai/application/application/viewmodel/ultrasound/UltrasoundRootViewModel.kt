package com.medical.doglyad.ai.application.viewmodel.ultrasound

import androidx.compose.runtime.*
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.controller.ReportGenerationController
import com.medical.doglyad.ai.application.viewmodel.DStateViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class UltrasoundRootViewModel
constructor(
    private val container: DependencyContainer,
) :
    DStateViewModel<UltrasoundRootStateInterface>(
        UltrasoundRootInitialState(),
    ) {
    var neuralModel by
        mutableStateOf(
            container.initialSettingsAI.selectedNeuralModelId?.let {
                container.ultrasoundExaminationNeuralModelsById[it]
            }
                ?: container
                    .ultrasoundExaminationNeuralModelDefault,
        )
        private set

    var isMarkdown by
        mutableStateOf(
            container.initialSettingsAI.isMarkdown,
        )
        private set

    var temperature by
        mutableStateOf(
            container.initialSettingsAI.temperature
                ?: container.applicationConfig.ultrasound.neuralModel
                    .temperature,
        )
        private set

    var maxTokens by
        mutableStateOf(
            container.initialSettingsAI.maxTokens
                ?: container.applicationConfig.ultrasound.neuralModel
                    .maxTokens,
        )
        private set

    var transcriberType by
        mutableStateOf(
            container.initialSettingsAI.transcriberType,
        )
        private set

    var transcriptParserType by
        mutableStateOf(
            container.initialSettingsAI.transcriptParserType,
        )
        private set

    var template by
        mutableStateOf<UltrasoundExaminationTemplate?>(
            null,
        )
        private set

    var userEmail by
        mutableStateOf(
            container.initialUserSettings.email,
        )
        private set

    var isNeedPatientConsent by
        mutableStateOf(
            container.initialUserSettings
                .isNeedPatientConsent,
        )
        private set

    var isRecommendationsIncluded by
        mutableStateOf(
            container.initialUserSettings
                .isRecommendationsIncluded,
        )
        private set

    var isPhotoRemarks by
        mutableStateOf(
            container.initialUserSettings.isPhotoRemarks,
        )
        private set

    var isDescriptionRemarks by
        mutableStateOf(
            container.initialUserSettings
                .isDescriptionRemarks,
        )
        private set

    val reportGenerations =
        ReportGenerationController(
            container.ultrasoundReportRepository,
            container.json,
            viewModelScope,
            ScanPhotoEncodingOptions(
                container.applicationConfig.ultrasound
                    .scanPhotoResizeMaxDimension,
                container.applicationConfig.ultrasound
                    .scanPhotoCompressionQuality,
            ),
        )
    private val changes =
        MutableStateFlow(
            0L,
        )
    private var templateTask: Job? = null

    val storedSettingsAI: SettingsAI
        get() =
            SettingsAI(
                transcriberType,
                transcriptParserType,
                neuralModel.id,
                isMarkdown,
                temperature,
                maxTokens,
            )

    val storedUserSettings: UserSettings
        get() =
            UserSettings(
                userEmail,
                isNeedPatientConsent,
                isRecommendationsIncluded,
                isPhotoRemarks,
                isDescriptionRemarks,
                container.initialUserSettings
                    .isRemarksVisible,
            )

    fun observeChanges(): Flow<Unit> = changes.map { Unit }

    fun onAppear() {
        if (templateTask != null) return
        val task =
            viewModelScope.launch(
                start = CoroutineStart.LAZY,
            ) {
                try {
                    val repository = container.templateRepository
                    val id = repository.getSelectedTemplateId()
                    val value =
                        if (id == null) null
                        else
                            repository.getTemplate(
                                id,
                                container
                                    .ultrasoundExaminationTypesById,
                            )
                    ensureActive()
                    if (repository.getSelectedTemplateId() != id) return@launch
                    if (id != null && value == null) repository.clearSelectedTemplateId()
                    ensureActive()
                    template = value
                    changes.value++
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                _: Exception,
                ) {} finally {
                    templateTask = null
                }
            }
        templateTask = task
        task.start()
    }

    suspend fun saveUserSettings(
        userEmail: String?,
        isNeedPatientConsent: Boolean,
        isRecommendationsIncluded: Boolean,
        isPhotoRemarks: Boolean,
        isDescriptionRemarks: Boolean,
    ) {
        val repository = container.userSettingsRepository
        repository.setUserEmail(
            userEmail,
        )
        repository.setIsRecommendationsIncluded(
            isRecommendationsIncluded,
        )
        repository.setIsPhotoRemarks(
            isPhotoRemarks,
        )
        repository.setIsDescriptionRemarks(
            isDescriptionRemarks,
        )
        repository.setIsNeedPatientConsent(
            isNeedPatientConsent,
        )
        this.userEmail = userEmail
        this.isNeedPatientConsent = isNeedPatientConsent
        this.isRecommendationsIncluded = isRecommendationsIncluded
        this.isPhotoRemarks = isPhotoRemarks
        this.isDescriptionRemarks = isDescriptionRemarks
        changes.value++
    }

    suspend fun saveIsNeedPatientConsent(
        isNeedPatientConsent: Boolean,
    ) {
        container.userSettingsRepository
            .setIsNeedPatientConsent(
                isNeedPatientConsent,
            )
        this.isNeedPatientConsent = isNeedPatientConsent
        changes.value++
    }

    suspend fun saveNeuralModel(
        model: UltrasoundExaminationNeuralModel,
    ) {
        container.settingsAIRepository.saveSettings(
            storedSettingsAI.copy(
                selectedNeuralModelId = model.id,
            ),
        )
        neuralModel = model
        changes.value++
    }

    suspend fun selectTemplate(
        template: UltrasoundExaminationTemplate,
    ) {
        container.templateRepository.setSelectedTemplateId(
            template.id,
        )
        this.template = template
        changes.value++
    }

    suspend fun resetTemplate() {
        container.templateRepository.clearSelectedTemplateId()
        template = null
        changes.value++
    }

    suspend fun saveSettingsAI(
        transcriberType: TranscriberType,
        transcriptParserType: TranscriptParserType,
        isMarkdown: Boolean,
        temperature: Double?,
        maxTokens: Int?,
    ) {
        val settings =
            SettingsAI(
                transcriberType,
                transcriptParserType,
                neuralModel.id,
                isMarkdown,
                temperature ?: this.temperature,
                maxTokens ?: this.maxTokens,
            )
        container.settingsAIRepository.saveSettings(
            settings,
        )
        this.isMarkdown = settings.isMarkdown
        this.temperature = settings.temperature ?: this.temperature
        this.maxTokens = settings.maxTokens ?: this.maxTokens
        this.transcriberType = settings.transcriberType
        this.transcriptParserType = settings.transcriptParserType
        changes.value++
    }

    suspend fun saveTemplate(
        template: UltrasoundExaminationTemplate,
        onChanged: () -> Unit = {},
    ) {
        container.templateRepository.saveTemplate(
            template,
        )
        if (this.template?.id == template.id) this.template = template
        changes.value++
        onChanged()
    }

    suspend fun deleteTemplate(
        id: String,
        onChanged: () -> Unit = {},
    ) {
        container.templateRepository.deleteTemplate(
            id,
        )
        val selectedId = container.templateRepository.getSelectedTemplateId()
        if (template?.id == id || selectedId == id) {
            container.templateRepository.clearSelectedTemplateId()
            template = null
        }
        changes.value++
        onChanged()
    }

    suspend fun onClinicalDataCleared(
        isAll: Boolean,
    ) {
        reportGenerations.stopAll()
        reportGenerations.clearMemory()
        if (!isAll) return
        templateTask?.cancelAndJoin()
        templateTask = null
        template = null
        neuralModel = container.ultrasoundExaminationNeuralModelDefault
        isMarkdown = false
        temperature = container.applicationConfig.ultrasound.neuralModel.temperature
        maxTokens = container.applicationConfig.ultrasound.neuralModel.maxTokens
        transcriberType = TranscriberType.speechRecognizer
        transcriptParserType = TranscriptParserType.server
        userEmail = null
        isNeedPatientConsent = true
        isRecommendationsIncluded = true
        isPhotoRemarks = true
        isDescriptionRemarks = true
        changes.value++
    }
}

val LocalUltrasoundRootViewModel =
    androidx.compose.runtime.staticCompositionLocalOf<UltrasoundRootViewModel> {
        error(
            "UltrasoundRootViewModel is provided by MainRootView",
        )
    }
