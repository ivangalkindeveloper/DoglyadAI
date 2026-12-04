package com.medical.doglyad.ai.module.scan

import android.content.Context
import androidx.compose.runtime.*
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.camera.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import io.ivangalkindeveloper.router.*
import java.time.LocalDate
import java.time.Period
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class ScanViewModel
constructor(
    container: DependencyContainer,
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
    private val observeExaminationChanges:
        () -> kotlinx.coroutines.flow.Flow<Unit>,
    private val getSelectedTemplate:
        () -> UltrasoundExaminationTemplate?,
    private val onTemplateSelected:
        suspend (UltrasoundExaminationTemplate) -> Unit,
    private val onTemplateReset: suspend () -> Unit,
    private val getNeuralModel:
        () -> UltrasoundExaminationNeuralModel,
    private val onNeuralModelSelected:
        suspend (UltrasoundExaminationNeuralModel) -> Unit,
    private val onStartReportGeneration:
        suspend (
            UltrasoundExaminationRequest
        ) -> UltrasoundExaminationReport,
    private val context: Context,
) :
    DModuleViewModel<ScanStateInterface>(
        ScanInitialState(),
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
                AnalyticsScreen.scan,
            ),
    ),
    DTextFieldFocusValidatingInterface<ScanFocus>,
    DraftableInterface<UltrasoundExaminationDraft, UltrasoundExaminationDraftForm> {
    var ultrasoundExaminationType by
        mutableStateOf(
            container.ultrasoundExaminationTypeDefault,
        )
        private set

    var photos by
        mutableStateOf<List<UltrasoundExaminationScanPhoto>>(
            emptyList(),
        )
        private set

    var focus by
        mutableStateOf<ScanFocus?>(
            null,
        )
        private set

    val examinationNumberTextController =
        DTextFieldController(
            isRequired = true,
            formatters =
                listOf(
                    DTextFieldMaxLengthFormatter(
                        container.applicationConfig.scan
                            .examinationNumberMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.scan
                                .examinationNumberMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.scan.examinationNumberMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )
    val patientNameTextController =
        DTextFieldController(
            isRequired = true,
            formatters =
                listOf(
                    DTextFieldMaxLengthFormatter(
                        container.applicationConfig.scan
                            .patientNameMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.scan
                                .patientNameMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.scan.patientNameMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )
    var patientGender by
        mutableStateOf(
            PatientGender.male,
        )
        private set

    var patientDateOfBirth by
        mutableStateOf(
            LocalDate.now().toString(),
        )
        private set

    val patientHeightCMTextController =
        DTextFieldController(
            isRequired = false,
            formatters =
                listOf(
                    DTextFieldDecimalFormatter(),
                    DTextFieldMaxLengthFormatter(
                        container.applicationConfig.scan
                            .patientHeightCMMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldDoubleRangeValidator(
                        Double.MIN_VALUE..Double.MAX_VALUE,
                        l10n[
                            L10NKey
                                .errorInvalidPatientHeightDescription],
                    ),
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.scan
                                .patientHeightCMMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.scan.patientHeightCMMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )
    val patientWeightKGTextController =
        DTextFieldController(
            isRequired = false,
            formatters =
                listOf(
                    DTextFieldDecimalFormatter(),
                    DTextFieldMaxLengthFormatter(
                        container.applicationConfig.scan
                            .patientWeightKGMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldDoubleRangeValidator(
                        Double.MIN_VALUE..Double.MAX_VALUE,
                        l10n[
                            L10NKey
                                .errorInvalidPatientWeightDescription],
                    ),
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.scan
                                .patientWeightKGMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.scan.patientWeightKGMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )
    val patientComplaintsTextController =
        DTextFieldController(
            isRequired = false,
            formatters =
                listOf(
                    DTextFieldMaxLengthFormatter(
                        container.applicationConfig.scan
                            .patientComplaintsMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.scan
                                .patientComplaintsMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.scan.patientComplaintsMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )
    val examinationDescriptionTextController =
        DTextFieldController(
            isRequired = true,
            formatters =
                listOf(
                    DTextFieldMaxLengthFormatter(
                        container.applicationConfig.scan
                            .examinationDescriptionMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.scan
                                .examinationDescriptionMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.scan.examinationDescriptionMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )
    var isPatientPreparedForExamination by
        mutableStateOf(
            true,
        )
        private set

    private var neuralModel by
        mutableStateOf(
            getNeuralModel(),
        )
        private set

    var template by
        mutableStateOf(
            getSelectedTemplate(),
        )
        private set

    override var settingsAI by
        mutableStateOf(
            getSettingsAI(),
        )
        private set

    val environmentType = container.environment.type
    private val config = container.applicationConfig.ultrasound
    var draftRestorationTask: Job? = null
        private set

    private val draftRestorationChangedFields = mutableSetOf<DraftField>()
    private val draftRestorationCancellables = mutableListOf<AutoCloseable>()
    private val draftGeneration = container.ultrasoundDraftRepository.getGeneration()
    override val draftAutosaver =
        DraftAutosaver<UltrasoundExaminationDraftForm>(
            viewModelScope,
            1000,
        )
    private var draftPhotosCancellable: AutoCloseable? = null
    private var cameraController: DCameraControllerInterface? = null
    private var examinationObservation: Job? = null
    private val draftObservers = mutableMapOf<DraftField, MutableSet<() -> Unit>>()
    private val textObservations = mutableListOf<AutoCloseable>()
    private val photoChanges =
        MutableStateFlow(
            photos,
        )

    val isPhotoLimitReached: Boolean
        get() = photos.size >= photoMaxCount

    val isTemplateCompatible: Boolean
        get() =
            template?.ultrasoundExaminationType?.id?.let { it == ultrasoundExaminationType.id }
                ?: true

    val photoMaxCount: Int
        get() = config.scanPhotoMaxNumber

    val selectedNeuralModelTitle: String
        get() = neuralModel.title

    private val defaultPatientDateOfBirth: String
        get() =
            LocalDate.now()
                .minusYears(
                    config.defaultPatientDateOfBirthGap
                        .toLong(),
                )
                .toString()

    override val focusList: List<DTextFieldFocusValidationItem<ScanFocus>>
        get() =
            listOf(
                DTextFieldFocusValidationItem(
                    ScanFocus.examinationNumber,
                    examinationNumberTextController,
                ),
                DTextFieldFocusValidationItem(
                    ScanFocus.patientName,
                    patientNameTextController,
                ),
                DTextFieldFocusValidationItem(
                    ScanFocus.patientHeightCM,
                    patientHeightCMTextController,
                ),
                DTextFieldFocusValidationItem(
                    ScanFocus.patientWeightKG,
                    patientWeightKGTextController,
                ),
                DTextFieldFocusValidationItem(
                    ScanFocus.patientComplaints,
                    patientComplaintsTextController,
                ),
                DTextFieldFocusValidationItem(
                    ScanFocus.examinationDescription,
                    examinationDescriptionTextController,
                ),
            )

    val isPreviousFieldFocusable: Boolean
        get() = focus?.ordinal?.let { it > 0 } ?: false

    val isNextFieldFocusable: Boolean
        get() = focus?.ordinal?.let { it < ScanFocus.entries.lastIndex } ?: false

    val speechButtonBadge: DButtonBadgeData?
        get() =
            when (
                subscriptionAvailability(
                    SubscriptionPaidFeature
                        .formCompletionViaMicrophone,
                )
            ) {
                SubscriptionFeatureAvailability.offered ->
                    DButtonBadgeData(
                        l10n[L10NKey.subscriptionProLabel],
                        isShimmering = true,
                    )
                SubscriptionFeatureAvailability.available,
                SubscriptionFeatureAvailability.unavailable -> null
            }

    val patientAge: Int
        get() =
            Period.between(
                    LocalDate.parse(
                        patientDateOfBirth.take(
                            10,
                        ),
                    ),
                    LocalDate.now(),
                )
                .years

    private val gallerySelectionLimit: Int
        get() =
            (photoMaxCount - photos.size).coerceAtLeast(
                0,
            )

    override fun onInit() {
        listOf(
                DraftField.examinationNumber to
                    examinationNumberTextController,
                DraftField.patientName to
                    patientNameTextController,
                DraftField.patientHeightCM to
                    patientHeightCMTextController,
                DraftField.patientWeightKG to
                    patientWeightKGTextController,
                DraftField.patientComplaints to
                    patientComplaintsTextController,
                DraftField.examinationDescription to
                    examinationDescriptionTextController,
            )
            .forEach { (field, controller) ->
                textObservations +=
                    controller.observeTextChanges {
                        publishDraftChange(
                            field,
                        )
                    }
            }
        startExaminationObservation()
        loadInitialDraft()
    }

    override fun onReappear() {
        startExaminationObservation()
        onResume()
    }

    override fun onDisappear() {
        super.onDisappear()
        examinationObservation?.cancel()
        examinationObservation = null
        if (state.value is ScanGenerationLoadingState)
            emit(
                ScanInitialState(),
            )
    }

    override fun onCleared() {
        draftAutosaver.stop()
        textObservations.forEach { it.close() }
        super.onCleared()
    }

    fun onBackground() {
        viewModelScope.launch {
            try {
                draftRestorationTask?.join()
                operationTask?.join()
                flushPendingDraftSave()
                waitForPendingDraftSave()
            } catch (
            error: CancellationException,
            ) {
                throw error
            } catch (
            error: Exception,
            ) {
                onDraftSaveFailed(
                    error,
                )
            }
        }
    }

    fun onResume() {
        if (isPreviewSnapshot) return
        when (state.value) {
            is ScanInitializationErrorState -> loadInitialDraft()
            else -> Unit
        }
    }

    fun onTapSettings() {
        analytics.buttonTapped(
            AnalyticsButton.scanSettings,
        )
        coordinator.screen(
            ScreenType.menu,
        )
    }

    fun onTapUltrasoundExaminationType() {
        analytics.buttonTapped(
            AnalyticsButton.scanUltrasoundExaminationType,
        )
        coordinator.sheet(
            SheetType.selectUltrasoundExaminationType,
            com.medical.doglyad.ai.module.selectultrasoundexaminationtype
                .SelectUltrasoundExaminationTypeArguments(
                    ultrasoundExaminationType,
                ) { selectedType ->
                    if (ultrasoundExaminationType != selectedType) {
                        container.ultrasoundReportRepository
                            .setSelectedExaminationTypeId(
                                selectedType.id,
                            )
                        currentCoroutineContext().ensureActive()
                        animate { ultrasoundExaminationType = selectedType }
                        publishDraftChange(
                            DraftField
                                .ultrasoundExaminationType,
                        )
                    }
                },
        )
    }

    fun onTapToolbarUp() {
        focus?.ordinal?.takeIf { it > 0 }?.let { focus = ScanFocus.entries[it - 1] }
    }

    fun onTapToolbarDown() {
        focus
            ?.ordinal
            ?.takeIf { it < ScanFocus.entries.lastIndex }
            ?.let { focus = ScanFocus.entries[it + 1] }
    }

    fun onFocusChanged(
        newFocus: ScanFocus?,
    ) {
        focus = newFocus
    }

    fun unfocus() {
        focus = null
    }

    fun onTapImport() {
        if (state.value is ScanGenerationLoadingState || isPhotoLimitReached) return
        analytics.buttonTapped(
            AnalyticsButton.scanImport,
        )
        unfocus()
        coordinator.sheet(
            SheetType.importMedia,
            com.medical.doglyad.ai.module.importmedia
                .ImportMediaArguments(
                    ::onTapCamera,
                    ::onTapGallery,
                ),
        )
    }

    fun onTapPhoto(
        photo: UltrasoundExaminationScanPhoto,
    ) {
        coordinator.screen(
            ScreenType.photoView,
            com.medical.doglyad.ai.module.photoview
                .PhotoViewArguments(
                    getPhotos = { photos },
                    observePhotoChanges = {
                        photoChanges.map { it to emptyList() }
                    },
                    initialPhotoID = photo.id,
                    onDelete = ::onTapDeletePhoto,
                ),
        )
    }

    fun onTapDeletePhoto(
        photo: UltrasoundExaminationScanPhoto,
    ) {
        if (photos.none { it.id == photo.id }) return
        analytics.buttonTapped(
            AnalyticsButton.scanDeletePhoto,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.itemCount to
                        AnalyticsValue.Int(
                            photos.size,
                        ),
                ),
            ),
        )
        updatePhotos(
            photos.filter { it.id != photo.id },
        )
    }

    fun onTapPatientGender(
        value: PatientGender,
    ) {
        analytics.buttonTapped(
            AnalyticsButton.scanPatientGender,
        )
        if (patientGender == value) return
        patientGender = value
        publishDraftChange(
            DraftField.patientGender,
        )
    }

    fun onTapPatientDateOfBirth() {
        analytics.buttonTapped(
            AnalyticsButton.scanPatientDateOfBirth,
        )
        coordinator.sheet(
            SheetType.selectDateOfBirth,
            com.medical.doglyad.ai.module.selectdateofbirth
                .SelectDateOfBirthArguments(
                    runCatching {
                            java.time.LocalDate.parse(
                                patientDateOfBirth,
                            )
                        }
                        .getOrNull(),
                ) { value ->
                    if (patientDateOfBirth != value.toString()) {
                        animate { patientDateOfBirth = value.toString() }
                        publishDraftChange(
                            DraftField.patientDateOfBirth,
                        )
                    }
                },
        )
    }

    fun onSubmit() {
        analytics.buttonTapped(
            AnalyticsButton.scanSubmit,
        )
        focus =
            focus?.ordinal?.let {
                ScanFocus.entries.getOrNull(
                    it + 1,
                )
            }
    }

    fun togglePatientPreparedForExamination() {
        isPatientPreparedForExamination = !isPatientPreparedForExamination
        publishDraftChange(
            DraftField.isPatientPreparedForExamination,
        )
    }

    fun onTapSelectedTemplate() {
        analytics.buttonTapped(
            AnalyticsButton.scanSelectedTemplate,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.hasCurrentValue to
                        AnalyticsValue.Bool(
                            getSelectedTemplate() != null,
                        ),
                ),
            ),
        )
        val typeId = ultrasoundExaminationType.id
        performLocalOperation(
            execute = {
                container.templateRepository
                    .getTemplates(
                        container
                            .ultrasoundExaminationTypesById,
                    )
                    .filter { it.ultrasoundExaminationType.id == typeId }
            },
            onSuccess = { templates ->
                if (templates.isEmpty()) {
                    coordinator.screen(
                        ScreenType.templateAdd,
                        com.medical.doglyad.ai.module.templateadd
                            .TemplateAddArguments(
                                onAddSuccess =
                                    onTemplateSelected,
                            ),
                    )
                } else {
                    coordinator.sheet(
                        SheetType.selectTemplate,
                        com.medical.doglyad.ai.module.selecttemplate
                            .SelectTemplateArguments(
                                templates,
                                getSelectedTemplate(),
                                onSelected =
                                    onTemplateSelected,
                            ),
                    )
                }
            },
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    fun onTapResetTemplate() {
        analytics.buttonTapped(
            AnalyticsButton.scanResetTemplate,
        )
        performLocalOperation(
            execute = { onTemplateReset() },
            onSuccess = {},
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    fun onTapNeuralModelSelection() {
        analytics.buttonTapped(
            AnalyticsButton.scanNeuralModelSelection,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.modelId to
                        AnalyticsValue.String(
                            getNeuralModel().id,
                        ),
                ),
            ),
        )
        coordinator.sheet(
            SheetType.selectNeuralModel,
            com.medical.doglyad.ai.module.selectneuralmodel
                .SelectNeuralModelArguments(
                    currentValue = getNeuralModel(),
                ) { model ->
                    onNeuralModelSelected(
                        model,
                    )
                },
        )
    }

    fun onTapSettingsAI() {
        analytics.buttonTapped(
            AnalyticsButton.scanSettingsAI,
        )
        coordinator.screen(
            ScreenType.settingsAI,
        )
    }

    fun onTapClear() {
        if (state.value is ScanGenerationLoadingState || operationTask != null) return
        analytics.buttonTapped(
            AnalyticsButton.scanClear,
        )
        val previous = state.value
        stopDraftRestoration()
        unfocus()
        performLocalOperation(
            execute = { clearDraftAndReset() },
            onSuccess = {
                emit(
                    ScanInitialState(),
                )
            },
            onFailure = {
                emit(
                    previous,
                )
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    fun onTapFillDevelopment() {
        if (
            environmentType !=
                com.medical.doglyad.ai.core.environment.EnvironmentType.development ||
                state.value is ScanGenerationLoadingState
        )
            return
        analytics.buttonTapped(
            AnalyticsButton.scanFill,
        )
        val type = container.ultrasoundExaminationTypesById[container.mockFactory.examinationTypeId]
        if (type == null) {
            messager.showUnknownError(
                l10n,
            )
            return
        }
        performLocalOperation(
            execute = {
                container.ultrasoundReportRepository
                    .setSelectedExaminationTypeId(
                        type.id,
                    )
            },
            onSuccess = {
                ultrasoundExaminationType = type
                publishDraftChange(
                    DraftField.ultrasoundExaminationType,
                )
                patientComplaintsTextController.setText(
                    container.mockFactory
                        .fillPatientComplaints(
                            l10n,
                        ),
                )
                examinationDescriptionTextController.setText(
                    container.mockFactory
                        .fillExaminationDescription(
                            l10n,
                        ),
                )
            },
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    fun onTapSpeech() {
        analytics.buttonTapped(
            AnalyticsButton.scanSpeech,
        )
        coordinator.run(
            SubscriptionPaidFeature
                .formCompletionViaMicrophone,
        ) {
            startSpeechFlow()
        }
    }

    fun onTapScan() {
        if (operationTask != null || state.value is ScanGenerationLoadingState) return
        analytics.buttonTapped(
            AnalyticsButton.scanGenerate,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.itemCount to
                        AnalyticsValue.Int(
                            photos.size,
                        ),
                    AnalyticsParameter.modelId to
                        AnalyticsValue.String(
                            getNeuralModel().id,
                        ),
                ),
            ),
        )
        firstInvalidFocus()?.let {
            focus = it
            return
        }
        if (draftRestorationTask != null || draftRestorationCancellables.isNotEmpty()) {
            stopDraftRestoration()
            startDraftObservation()
            saveCurrentDraft(
                true,
            )
        }
        unfocus()
        performLocalOperation(
            execute = {
                container.userSettingsRepository.getIsNeedPatientConsent()
            },
            onSuccess = { isNeedPatientConsent ->
                if (isNeedPatientConsent) {
                    coordinator.sheet(
                        SheetType.patientConsent,
                        com.medical.doglyad.ai.module.patientconsent
                            .PatientConsentArguments(
                                ::prepareReportGeneration,
                            ),
                    )
                } else prepareReportGeneration()
            },
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    override suspend fun loadDraft(): UltrasoundExaminationDraft? {
        return container.ultrasoundDraftRepository.getDraft()
    }

    override fun applyDraft(
        draft: UltrasoundExaminationDraft,
    ) {
        updatePhotos(
            draft.photos.take(
                photoMaxCount,
            ),
        )
        val form = draft.form
        examinationNumberTextController.restoreText(
            form.examinationNumber,
        )
        patientNameTextController.restoreText(
            form.patientName,
        )
        patientGender = form.patientGender
        publishDraftChange(
            DraftField.patientGender,
        )
        patientDateOfBirth = form.patientDateOfBirth
        publishDraftChange(
            DraftField.patientDateOfBirth,
        )
        patientHeightCMTextController.restoreText(
            form.patientHeightCM,
        )
        patientWeightKGTextController.restoreText(
            form.patientWeightKG,
        )
        patientComplaintsTextController.restoreText(
            form.patientComplaints,
        )
        examinationDescriptionTextController.restoreText(
            form.examinationDescription,
        )
        isPatientPreparedForExamination = form.isPatientPreparedForExamination
        publishDraftChange(
            DraftField.isPatientPreparedForExamination,
        )
    }

    override suspend fun clearDraft() =
        container.ultrasoundDraftRepository.clearDraft(
            draftGeneration,
        )

    override fun makeDraftSnapshot(): UltrasoundExaminationDraftForm =
        UltrasoundExaminationDraftForm(
            examinationNumberTextController.text,
            patientNameTextController.text,
            patientGender,
            patientDateOfBirth,
            patientHeightCMTextController.text,
            patientWeightKGTextController.text,
            patientComplaintsTextController.text,
            examinationDescriptionTextController.text,
            isPatientPreparedForExamination,
        )

    override suspend fun saveDraftSnapshot(
        draft: UltrasoundExaminationDraftForm,
    ) =
        container.ultrasoundDraftRepository.saveForm(
            draftGeneration,
            draft,
        )

    override fun onDraftSaveFailed(
        error: Throwable,
    ) {
        messager.show(
            DMessageType.error,
            l10n[L10NKey.scanDraftSaveErrorMessageTitle],
            l10n[
                L10NKey.scanDraftSaveErrorMessageDescription],
        )
    }

    override fun draftChangePublishers(): List<((() -> Unit) -> AutoCloseable)> =
        DraftField.entries
            .filter { it != DraftField.photos && it != DraftField.ultrasoundExaminationType }
            .map { field ->
                { observer ->
                    observeDraftChange(
                        field,
                        observer,
                    )
                }
            }

    private fun loadInitialDraft() {
        if (draftRestorationTask != null) return
        trackDraftRestorationChanges()
        emit(
            ScanInitialState(),
        )
        val task =
            viewModelScope.launch(
                start = CoroutineStart.LAZY,
            ) {
                try {
                    val typeID = container.ultrasoundReportRepository.getSelectedExaminationTypeId()
                    val draft = loadDraft()
                    val defaults =
                        if (draft == null) {
                            val count =
                                try {
                                    container.ultrasoundReportRepository.getReportsCount()
                                } catch (
                                error: CancellationException,
                                ) {
                                    throw error
                                } catch (
                                error: Exception,
                                ) {
                                    null
                                }
                            count?.let {
                                makeDefaults(
                                    it,
                                )
                            }
                        } else null
                    ensureActive()
                    cancelDraftRestorationObservers()
                    applyInitialDraft(
                        draft?.form ?: defaults,
                        draft?.photos,
                        typeID,
                    )
                    val isEdited = draftRestorationChangedFields.isNotEmpty()
                    val isPhotosChanged = DraftField.photos in draftRestorationChangedFields
                    draftRestorationChangedFields.clear()
                    draftRestorationTask = null
                    startDraftObservation()
                    if (isEdited)
                        saveCurrentDraft(
                            isPhotosChanged,
                        )
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (isActive) {
                        draftRestorationTask = null
                        emit(
                            ScanInitializationErrorState(
                                error,
                            ),
                        )
                        messager.showUnknownError(
                            l10n,
                        )
                    }
                }
            }
        draftRestorationTask = task
        task.start()
    }

    private fun trackDraftRestorationChanges() {
        if (draftRestorationCancellables.isNotEmpty()) return
        DraftField.entries.forEach { field ->
            draftRestorationCancellables +=
                observeDraftChange(
                    field,
                ) {
                    draftRestorationChangedFields.add(
                        field,
                    )
                }
        }
    }

    private fun applyInitialDraft(
        form: UltrasoundExaminationDraftForm?,
        savedPhotos: List<UltrasoundExaminationScanPhoto>?,
        typeID: String?,
    ) {
        if (savedPhotos != null && DraftField.photos !in draftRestorationChangedFields)
            updatePhotos(
                savedPhotos.take(
                    photoMaxCount,
                ),
            )
        if (DraftField.ultrasoundExaminationType !in draftRestorationChangedFields) {
            container.ultrasoundExaminationTypesById[typeID]?.let { ultrasoundExaminationType = it }
        }
        if (form == null) return
        listOf(
                Triple(
                    DraftField.examinationNumber,
                    examinationNumberTextController,
                    form.examinationNumber,
                ),
                Triple(
                    DraftField.patientName,
                    patientNameTextController,
                    form.patientName,
                ),
                Triple(
                    DraftField.patientHeightCM,
                    patientHeightCMTextController,
                    form.patientHeightCM,
                ),
                Triple(
                    DraftField.patientWeightKG,
                    patientWeightKGTextController,
                    form.patientWeightKG,
                ),
                Triple(
                    DraftField.patientComplaints,
                    patientComplaintsTextController,
                    form.patientComplaints,
                ),
                Triple(
                    DraftField.examinationDescription,
                    examinationDescriptionTextController,
                    form.examinationDescription,
                ),
            )
            .forEach { (field, controller, value) ->
                if (field !in draftRestorationChangedFields)
                    controller.restoreText(
                        value,
                    )
            }
        if (DraftField.patientGender !in draftRestorationChangedFields)
            patientGender = form.patientGender
        if (DraftField.patientDateOfBirth !in draftRestorationChangedFields)
            patientDateOfBirth = form.patientDateOfBirth
        if (DraftField.isPatientPreparedForExamination !in draftRestorationChangedFields)
            isPatientPreparedForExamination = form.isPatientPreparedForExamination
    }

    private fun stopDraftRestoration() {
        draftRestorationTask?.cancel()
        draftRestorationTask = null
        cancelDraftRestorationObservers()
        draftRestorationChangedFields.clear()
    }

    private fun saveCurrentDraft(
        isPhotosChanged: Boolean,
    ) {
        val form = makeDraftSnapshot()
        val currentPhotos = photos
        draftAutosaver.enqueue {
            saveDraftSnapshot(
                form,
            )
            if (isPhotosChanged)
                container.ultrasoundDraftRepository
                    .savePhotos(
                        draftGeneration,
                        currentPhotos,
                        form,
                    )
        }
    }

    private fun startDraftObservation() {
        startDraftAutosave()
        draftPhotosCancellable?.close()
        draftPhotosCancellable =
            observeDraftChange(
                DraftField.photos,
            ) {
                saveDraftPhotos(
                    photos,
                )
            }
    }

    private fun stopDraftObservation() {
        stopDraftAutosave()
        draftPhotosCancellable?.close()
        draftPhotosCancellable = null
    }

    private fun saveDraftPhotos(
        draftPhotos: List<UltrasoundExaminationScanPhoto>,
    ) {
        val currentForm = makeDraftSnapshot()
        draftAutosaver.enqueue {
            container.ultrasoundDraftRepository.savePhotos(
                draftGeneration,
                draftPhotos,
                currentForm,
            )
        }
    }

    private fun onTapCamera() {
        if (state.value is ScanGenerationLoadingState || isPhotoLimitReached) return
        analytics.buttonTapped(
            AnalyticsButton.scanCamera,
        )
        unfocus()
        performLocalOperation(
            execute = {
                container.permissionManager.isGranted(
                    com.medical.doglyad.ai.application.manager.PermissionType
                        .camera,
                )
            },
            onSuccess = { isGranted ->
                if (!isGranted)
                    coordinator.sheet(
                        SheetType.permissionCamera,
                    )
                else {
                    val controller =
                        cameraController
                            ?: DCameraControllerFactory.make(
                                    context,
                                )
                                .also { cameraController = it }
                    coordinator.sheet(
                        SheetType.scanCamera,
                        com.medical.doglyad.ai.module.scancamera
                            .ScanCameraArguments(
                                controller,
                                { photos },
                                ::updatePhotos,
                                photoMaxCount,
                            ),
                    )
                }
            },
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    private fun onTapGallery() {
        if (state.value is ScanGenerationLoadingState || isPhotoLimitReached) return
        analytics.buttonTapped(
            AnalyticsButton.scanGallery,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.selectionLimit to
                        AnalyticsValue.Int(
                            gallerySelectionLimit,
                        ),
                ),
            ),
        )
        performLocalOperation(
            execute = {
                container.permissionManager.isGranted(
                    com.medical.doglyad.ai.application.manager.PermissionType
                        .photoLibrary,
                )
            },
            onSuccess = { isGranted ->
                if (!isGranted)
                    coordinator.sheet(
                        SheetType.permissionPhotoLibrary,
                    )
                else
                    coordinator.sheet(
                        SheetType.photoLibraryPicker,
                        com.medical.doglyad.ai.module.photolibrarypicker
                            .PhotoLibraryPickerArguments(
                                gallerySelectionLimit,
                                ::onSelectGalleryImages,
                            ),
                    )
            },
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    private fun onSelectGalleryImages(
        images: List<android.graphics.Bitmap>,
    ) {
        if (photos.size >= photoMaxCount) {
            images.forEach(
                android.graphics.Bitmap::recycle,
            )
            return
        }
        val availableCount = photoMaxCount - photos.size
        viewModelScope.launch {
            try {
                val newPhotos =
                    images
                        .take(
                            availableCount,
                        )
                        .map {
                            UltrasoundExaminationScanPhoto
                                .make(
                                    it,
                                )
                        }
                ensureActive()
                updatePhotos(
                    photos +
                        newPhotos.take(
                            (photoMaxCount - photos.size)
                                .coerceAtLeast(
                                    0,
                                ),
                        ),
                )
            } catch (
            error: CancellationException,
            ) {
                throw error
            } catch (
            _: Exception,
            ) {
                messager.showUnknownError(
                    l10n,
                )
            } finally {
                images.forEach(
                    android.graphics.Bitmap::recycle,
                )
            }
        }
    }

    private fun startSpeechFlow() {
        performLocalOperation(
            execute = {
                container.permissionManager.isGranted(
                    com.medical.doglyad.ai.application.manager.PermissionType
                        .microphone,
                )
            },
            onSuccess = { isGranted ->
                if (!isGranted)
                    coordinator.sheet(
                        SheetType.permissionSpeech,
                    )
                else {
                    val examinationType = ultrasoundExaminationType
                    coordinator.sheet(
                        SheetType.scanSpeech,
                        com.medical.doglyad.ai.module.scanspeech
                            .ScanSpeechArguments(
                                examinationType,
                            ) { proposals ->
                                val updatedForm =
                                    ScanFormPatch.apply(
                                        proposals,
                                        makeDraftSnapshot(),
                                    )
                                if (
                                    ultrasoundExaminationType.id != examinationType.id ||
                                        updatedForm == null
                                )
                                    false
                                else {
                                    applyDraft(
                                        UltrasoundExaminationDraft(
                                            updatedForm,
                                            photos,
                                        ),
                                    )
                                    true
                                }
                            },
                    )
                }
            },
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    private fun prepareReportGeneration() {
        if (operationTask != null || state.value is ScanGenerationLoadingState) return
        val task =
            viewModelScope.launch(
                start = CoroutineStart.LAZY,
            ) {
                try {
                    yield()
                    when (coordinator.prepareReportGeneration()) {
                        com.medical.doglyad.ai.application.coordinator.NavigationResolution
                            .routed -> Unit
                        com.medical.doglyad.ai.application.coordinator.NavigationResolution
                            .proceed -> performScan()
                    }
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (isActive) {
                        when (state.value) {
                            is ScanGenerationLoadingState ->
                                onGenerationFailed(
                                    error,
                                )
                            else ->
                                messager.showUnknownError(
                                    l10n,
                                )
                        }
                    }
                } finally {
                    if (operationTask === currentCoroutineContext()[Job]) operationTask = null
                }
            }
        operationTask = task
        task.start()
    }

    private suspend fun performScan() {
        val number = examinationNumberTextController.value ?: return
        val name = patientNameTextController.value ?: return
        val description = examinationDescriptionTextController.value ?: return
        val snapshot = makeDraftSnapshot()
        val examinationData =
            UltrasoundExaminationData(
                ultrasoundExaminationType.id,
                photos,
                number,
                name,
                patientGender,
                patientDateOfBirth.take(
                    10,
                ) + "T00:00:00Z",
                patientHeightCMTextController.value
                    ?.toDoubleOrNull(),
                patientWeightKGTextController.value
                    ?.toDoubleOrNull(),
                patientComplaintsTextController.value,
                description,
                isPatientPreparedForExamination,
                true,
            )
        val settings = getSettingsAI()
        val template = getSelectedTemplate()?.content
        emit(
            ScanGenerationLoadingState(
                snapshot,
            ),
        )
        val request =
            UltrasoundExaminationRequest(
                settings,
                examinationData,
                template,
                container.userSettingsRepository
                    .getIsRecommendationsIncluded(),
                container.userSettingsRepository
                    .getIsPhotoRemarks(),
                container.userSettingsRepository
                    .getIsDescriptionRemarks(),
            )
        currentCoroutineContext().ensureActive()
        val report =
            onStartReportGeneration(
                request,
            )
        currentCoroutineContext().ensureActive()
        finishScan(
            report,
            snapshot,
        )
    }

    private suspend fun finishScan(
        report: UltrasoundExaminationReport,
        snapshot: UltrasoundExaminationDraftForm,
    ) {
        if (
            snapshot == makeDraftSnapshot() &&
                report.examinationData.photos.map { it.id } == photos.map { it.id }
        ) {
            try {
                clearDraftAndReset()
            } catch (
            error: CancellationException,
            ) {
                throw error
            } catch (
            error: Exception,
            ) {
                onDraftSaveFailed(
                    error,
                )
            }
        }
        currentCoroutineContext().ensureActive()
        emit(
            ScanInitialState(),
        )
        coordinator.sheet(
            SheetType.reportReceived,
            com.medical.doglyad.ai.module.reportreceived
                .ReportReceivedArguments(
                    report = report,
                ),
        )
    }

    private fun onGenerationFailed(
        error: Throwable,
    ) {
        emit(
            ScanErrorState(
                error,
            ),
        )
        messager.showUnknownError(
            l10n,
        )
    }

    private suspend fun clearDraftAndReset() {
        stopDraftObservation()
        trackDraftRestorationChanges()
        try {
            waitForPendingDraftSave()
            clearDraft()
            val reportsCount = container.ultrasoundReportRepository.getReportsCount()
            currentCoroutineContext().ensureActive()
            cancelDraftRestorationObservers()
            applyInitialDraft(
                makeDefaults(
                    reportsCount,
                ),
                null,
                null,
            )
            if (DraftField.photos !in draftRestorationChangedFields)
                updatePhotos(
                    emptyList(),
                )
        } finally {
            val isEdited = draftRestorationChangedFields.isNotEmpty()
            cancelDraftRestorationObservers()
            draftRestorationChangedFields.clear()
            startDraftObservation()
            if (isEdited)
                saveCurrentDraft(
                    true,
                )
        }
    }

    private fun makeDefaults(
        reportsCount: Int,
    ): UltrasoundExaminationDraftForm =
        UltrasoundExaminationDraftForm(
            l10n.text(
                L10NKey.scanExaminationDefaultNumberLabel,
                mapOf(
                    L10NParameter.count to
                        reportsCount.toString(),
                ),
            ),
            l10n.text(
                L10NKey.scanPatientDefaultNameLabel,
                mapOf(
                    L10NParameter.count to
                        reportsCount.toString(),
                ),
            ),
            PatientGender.male,
            defaultPatientDateOfBirth,
            "",
            "",
            "",
            "",
            true,
        )

    private fun updatePhotos(
        value: List<UltrasoundExaminationScanPhoto>,
    ) {
        if (photos == value) return
        animate { photos = value }
        photoChanges.value = value
        publishDraftChange(
            DraftField.photos,
        )
    }

    private fun startExaminationObservation() {
        if (examinationObservation == null)
            examinationObservation =
                viewModelScope.launch {
                    observeExaminationChanges().collect {
                        settingsAI = getSettingsAI()
                        neuralModel = getNeuralModel()
                        template = getSelectedTemplate()
                    }
                }
    }

    private fun observeDraftChange(
        field: DraftField,
        observer: () -> Unit,
    ): AutoCloseable {
        draftObservers
            .getOrPut(
                field,
            ) {
                mutableSetOf()
            }
            .add(
                observer,
            )
        return AutoCloseable {
            draftObservers[field]?.remove(
                observer,
            )
        }
    }

    private fun publishDraftChange(
        field: DraftField,
    ) {
        draftObservers[field]?.toList()?.forEach { it() }
    }

    private fun cancelDraftRestorationObservers() {
        draftRestorationCancellables.forEach { it.close() }
        draftRestorationCancellables.clear()
    }

    private enum class DraftField {
        examinationNumber,
        patientName,
        patientGender,
        patientDateOfBirth,
        patientHeightCM,
        patientWeightKG,
        patientComplaints,
        examinationDescription,
        isPatientPreparedForExamination,
        photos,
        ultrasoundExaminationType,
    }
}
