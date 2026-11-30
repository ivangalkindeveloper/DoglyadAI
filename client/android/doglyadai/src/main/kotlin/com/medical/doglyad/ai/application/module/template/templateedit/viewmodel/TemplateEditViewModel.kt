package com.medical.doglyad.ai.module.templateedit

import androidx.compose.runtime.*
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.*

class TemplateEditViewModel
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
    private val messager: DMessager,
    private val arguments: TemplateEditArguments,
    private val onSaveTemplate:
        suspend (UltrasoundExaminationTemplate) -> Unit,
    private val onDeleteTemplate: suspend (String) -> Unit,
) :
    DModuleViewModel<TemplateEditStateInterface>(
        TemplateEditInitialState(),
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
                AnalyticsScreen.templateEdit,
            ),
    ),
    DTextFieldFocusValidatingInterface<TemplateEditFocus> {
    var focus by
        mutableStateOf<TemplateEditFocus?>(
            null,
        )
        private set

    var ultrasoundExaminationType by
        mutableStateOf(
            container.ultrasoundExaminationTypeDefault,
        )
        private set

    val nameTextController =
        DTextFieldController(
            isRequired = true,
            formatters =
                listOf(
                    DTextFieldMaxLengthFormatter(
                        container.applicationConfig.templateEdit
                            .nameMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.templateEdit
                                .nameMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.templateEdit.nameMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )
    val templateTextController =
        DTextFieldController(
            isRequired = true,
            formatters =
                listOf(
                    DTextFieldMaxLengthFormatter(
                        container.applicationConfig.templateEdit
                            .contentMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.templateEdit
                                .contentMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.templateEdit.contentMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )
    private var isNameEdited = false
    private var isContentEdited = false
    private var isExaminationTypeEdited = false
    private var isTemplateRestored = false
    private var nameObservation: AutoCloseable? = null
    private var contentObservation: AutoCloseable? = null
    private var initializationTask: Job? = null
    private var initializationReadID: Any? = null
    override val focusList: List<DTextFieldFocusValidationItem<TemplateEditFocus>>
        get() =
            listOf(
                DTextFieldFocusValidationItem(
                    TemplateEditFocus.name,
                    nameTextController,
                ),
                DTextFieldFocusValidationItem(
                    TemplateEditFocus.content,
                    templateTextController,
                ),
            )

    val isPreviousFieldFocusable
        get() =
            when (focus) {
                TemplateEditFocus.name,
                null -> false
                TemplateEditFocus.content -> true
            }

    val isNextFieldFocusable
        get() =
            when (focus) {
                TemplateEditFocus.name -> true
                TemplateEditFocus.content,
                null -> false
            }

    override fun onInit() {
        initializationTask?.cancel()
        val readID = Any()
        initializationReadID = readID
        if (nameObservation == null)
            nameObservation = nameTextController.observeTextChanges { isNameEdited = true }
        if (contentObservation == null)
            contentObservation =
                templateTextController.observeTextChanges { isContentEdited = true }
        initializationTask =
            viewModelScope.launch {
                try {
                    val types = container.ultrasoundExaminationTypesById
                    val template =
                        container.templateRepository
                            .getTemplate(
                                arguments.templateId,
                                types,
                            )
                    if (!isActive || initializationReadID !== readID) return@launch
                    if (template == null)
                        throw java.io.FileNotFoundException(
                            "Template is absent",
                        )
                    cancelInputObservations()
                    if (!isExaminationTypeEdited)
                        ultrasoundExaminationType =
                            types[template.ultrasoundExaminationType.id]
                                ?: container.ultrasoundExaminationTypeDefault
                    if (!isNameEdited)
                        nameTextController.restoreText(
                            template.name,
                        )
                    if (!isContentEdited)
                        templateTextController.restoreText(
                            template.content,
                        )
                    isTemplateRestored = true
                    emit(
                        TemplateEditInitialState(),
                    )
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (isActive && initializationReadID === readID) {
                        emit(
                            TemplateEditInitializationErrorState(
                                error,
                            ),
                        )
                        messager.show(
                            DMessageType.error,
                            l10n[L10NKey.errorUnknownTitle],
                            l10n[
                                L10NKey
                                    .errorUnknownDescription],
                        )
                    }
                } finally {
                    if (initializationReadID === readID) {
                        initializationReadID = null
                        initializationTask = null
                    }
                }
            }
    }

    override fun onReappear() {
        if (!isTemplateRestored) onInit()
    }

    fun onTapRetryInitialization() = onInit()

    override fun onDisappear() {
        super.onDisappear()
        cancelInputObservations()
        initializationTask?.cancel()
        initializationTask = null
        initializationReadID = null
    }

    fun onTapBack() {
        analytics.buttonTapped(
            AnalyticsButton.templateEditBack,
        )
        cancelOperationTask()
        cancelInputObservations()
        initializationTask?.cancel()
        initializationReadID = null
        coordinator.pop()
    }

    fun onFocusChanged(
        newFocus: TemplateEditFocus?,
    ) {
        focus = newFocus
    }

    fun unfocus() {
        focus = null
    }

    fun onSubmit() {
        analytics.buttonTapped(
            AnalyticsButton.templateEditSubmit,
        )
        focus =
            when (focus) {
                TemplateEditFocus.name -> TemplateEditFocus.content
                TemplateEditFocus.content,
                null -> null
            }
    }

    fun onTapToolbarUp() {
        when (focus) {
            TemplateEditFocus.name,
            null -> Unit
            TemplateEditFocus.content -> focus = TemplateEditFocus.name
        }
    }

    fun onTapToolbarDown() {
        when (focus) {
            TemplateEditFocus.name -> focus = TemplateEditFocus.content
            TemplateEditFocus.content,
            null -> Unit
        }
    }

    fun onTapExaminationType() {
        analytics.buttonTapped(
            AnalyticsButton.templateEditExaminationType,
        )
        coordinator.sheet(
            SheetType.selectUltrasoundExaminationType,
            com.medical.doglyad.ai.module.selectultrasoundexaminationtype
                .SelectUltrasoundExaminationTypeArguments(
                    ultrasoundExaminationType,
                ) {
                    animate {
                        isExaminationTypeEdited = true
                        ultrasoundExaminationType = it
                    }
                },
        )
    }

    fun onTapSave() {
        if (initializationReadID != null) return
        when (state.value) {
            is TemplateEditInitializationErrorState -> return
            else -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.templateEditSave,
        )
        firstInvalidFocus()?.let {
            focus = it
            return
        }
        val name = nameTextController.value ?: return
        val content = templateTextController.value ?: return
        unfocus()
        val template =
            UltrasoundExaminationTemplate(
                arguments.templateId,
                ultrasoundExaminationType,
                name,
                content,
            )
        performLocalOperation(
            execute = {
                onSaveTemplate(
                    template,
                )
            },
            onSuccess = {
                messager.show(
                    DMessageType.success,
                    l10n[L10NKey.templateSavedSuccessTitle],
                    l10n[
                        L10NKey
                            .templateSavedSuccessDescription],
                )
                if (
                    nameTextController.value == template.name &&
                        templateTextController.value == template.content &&
                        ultrasoundExaminationType == template.ultrasoundExaminationType
                )
                    coordinator.pop()
            },
            onFailure = { error ->
                emit(
                    TemplateEditErrorState(
                        error,
                    ),
                )
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    fun onTapDelete() {
        when (state.value) {
            is TemplateEditInitializationErrorState -> return
            else -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.templateEditDelete,
        )
        coordinator.sheet(
            SheetType.templateDelete,
            com.medical.doglyad.ai.module.templatedelete
                .TemplateDeleteArguments(
                    ::deleteTemplate,
                ),
        )
    }

    private fun deleteTemplate() {
        when (state.value) {
            is TemplateEditInitializationErrorState -> return
            else -> Unit
        }
        unfocus()
        performLocalOperation(
            execute = {
                onDeleteTemplate(
                    arguments.templateId,
                )
            },
            onSuccess = {
                messager.show(
                    DMessageType.success,
                    l10n[
                        L10NKey.templateDeletedSuccessTitle],
                    l10n[
                        L10NKey
                            .templateDeletedSuccessDescription],
                )
                coordinator.pop()
            },
            onFailure = { error ->
                emit(
                    TemplateEditErrorState(
                        error,
                    ),
                )
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    private fun cancelInputObservations() {
        nameObservation?.close()
        nameObservation = null
        contentObservation?.close()
        contentObservation = null
    }
}
