package com.medical.doglyad.ai.module.templateadd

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

class TemplateAddViewModel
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
    private val onSaveTemplate:
        suspend (UltrasoundExaminationTemplate) -> Unit,
) :
    DModuleViewModel<TemplateAddStateInterface>(
        TemplateAddInitialState(),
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
                AnalyticsScreen.templateAdd,
            ),
    ),
    DTextFieldFocusValidatingInterface<TemplateAddFocus> {
    var focus by
        mutableStateOf<TemplateAddFocus?>(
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
                        container.applicationConfig.templateAdd
                            .nameMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.templateAdd
                                .nameMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.templateAdd.nameMaxLength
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
                        container.applicationConfig.templateAdd
                            .contentMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.templateAdd
                                .contentMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.templateAdd.contentMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )
    private val templateId = java.util.UUID.randomUUID().toString()
    private var initializationTask: Job? = null
    private var initializationReadID: Any? = null
    override val focusList: List<DTextFieldFocusValidationItem<TemplateAddFocus>>
        get() =
            listOf(
                DTextFieldFocusValidationItem(
                    TemplateAddFocus.name,
                    nameTextController,
                ),
                DTextFieldFocusValidationItem(
                    TemplateAddFocus.content,
                    templateTextController,
                ),
            )

    val isPreviousFieldFocusable
        get() =
            when (focus) {
                TemplateAddFocus.name,
                null -> false
                TemplateAddFocus.content -> true
            }

    val isNextFieldFocusable
        get() =
            when (focus) {
                TemplateAddFocus.name -> true
                TemplateAddFocus.content,
                null -> false
            }

    override fun onInit() {
        initializationTask?.cancel()
        val readID = Any()
        initializationReadID = readID
        val initialTypeID = ultrasoundExaminationType.id
        initializationTask =
            viewModelScope.launch {
                try {
                    val id = container.ultrasoundReportRepository.getSelectedExaminationTypeId()
                    if (!isActive || initializationReadID !== readID) return@launch
                    if (ultrasoundExaminationType.id == initialTypeID)
                        container.ultrasoundExaminationTypesById[id]?.let {
                            ultrasoundExaminationType = it
                        }
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                _: Exception,
                ) {} finally {

                    if (initializationReadID === readID) {
                        initializationReadID = null
                        initializationTask = null
                    }
                }
            }
    }

    override fun onDisappear() {
        super.onDisappear()
        initializationTask?.cancel()
        initializationTask = null
        initializationReadID = null
    }

    fun onTapBack() {
        analytics.buttonTapped(
            AnalyticsButton.templateAddBack,
        )
        cancelOperationTask()
        initializationTask?.cancel()
        initializationReadID = null
        coordinator.pop()
    }

    fun onFocusChanged(
        newFocus: TemplateAddFocus?,
    ) {
        focus = newFocus
    }

    fun unfocus() {
        focus = null
    }

    fun onSubmit() {
        analytics.buttonTapped(
            AnalyticsButton.templateAddSubmit,
        )
        focus =
            when (focus) {
                TemplateAddFocus.name -> TemplateAddFocus.content
                TemplateAddFocus.content,
                null -> null
            }
    }

    fun onTapToolbarUp() {
        when (focus) {
            TemplateAddFocus.name,
            null -> Unit
            TemplateAddFocus.content -> focus = TemplateAddFocus.name
        }
    }

    fun onTapToolbarDown() {
        when (focus) {
            TemplateAddFocus.name -> focus = TemplateAddFocus.content
            TemplateAddFocus.content,
            null -> Unit
        }
    }

    fun onTapExaminationType() {
        initializationTask?.cancel()
        initializationReadID = null
        analytics.buttonTapped(
            AnalyticsButton.templateAddExaminationType,
        )
        coordinator.sheet(
            SheetType.selectUltrasoundExaminationType,
            com.medical.doglyad.ai.module.selectultrasoundexaminationtype
                .SelectUltrasoundExaminationTypeArguments(
                    ultrasoundExaminationType,
                ) {
                    ultrasoundExaminationType = it
                },
        )
    }

    fun onTapReadyMadeTemplates() {
        analytics.buttonTapped(
            AnalyticsButton.templateAddReadyMadeTemplates,
        )
        unfocus()
        coordinator.screen(
            ScreenType.readyMadeTemplateList,
            com.medical.doglyad.ai.module.readymadetemplatelist
                .ReadyMadeTemplateListArguments(
                    ::onReadyMadeTemplateSelected,
                ),
        )
    }

    fun onTapSave() {
        initializationTask?.cancel()
        initializationReadID = null
        analytics.buttonTapped(
            AnalyticsButton.templateAddSave,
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
                templateId,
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
                    TemplateAddErrorState(
                        error,
                    ),
                )
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    private fun onReadyMadeTemplateSelected(
        template: UltrasoundExaminationReadyMadeTemplate,
    ) {
        initializationTask?.cancel()
        initializationReadID = null
        val type =
            container.getUltrasoundExaminationTypeById(
                template.examinationType,
            ) ?: return
        ultrasoundExaminationType = type
        nameTextController.restoreText(
            template.title,
        )
        templateTextController.restoreText(
            template.content,
        )
    }
}
