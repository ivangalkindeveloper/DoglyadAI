package com.medical.doglyad.ai.module.readymadetemplatelist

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
import kotlinx.coroutines.*

class ReadyMadeTemplateListViewModel
constructor(
    private val messager: DMessager,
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
    private val arguments: ReadyMadeTemplateListArguments,
) :
    DModuleViewModel<ReadyMadeTemplateListStateInterface>(
        ReadyMadeTemplateListLoadingState(),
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
                AnalyticsScreen.readyMadeTemplateList,
            ),
    ) {
    var focus by
        mutableStateOf<ReadyMadeTemplateListFocus?>(
            null,
        )
        private set

    val searchTextController =
        DTextFieldController(
            formatters =
                listOf(
                    DTextFieldMaxLengthFormatter(
                        container.applicationConfig.readyMadeTemplateList
                            .searchMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.readyMadeTemplateList
                                .searchMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.readyMadeTemplateList
                                        .searchMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )
    private val query: String?
        get() = searchTextController.value?.trim()?.takeIf { it.isNotEmpty() }

    val filteredTemplates: List<UltrasoundExaminationReadyMadeTemplate>
        get() {
            val templates =
                when (val current = state.value) {
                    is ReadyMadeTemplateListSuccessState -> current.templates
                    else -> return emptyList()
                }
            return filteredTemplates(
                templates,
            )
        }

    val emptyDescription: String
        get() =
            l10n[
                if (query == null) L10NKey.readyMadeTemplateListEmptyDescription
                else L10NKey.readyMadeTemplateListSearchEmptyDescription]

    private val typesById
        get() = container.ultrasoundExaminationTypesById

    override fun onInit() = loadTemplates()

    fun filteredTemplates(
        templates:
            List<UltrasoundExaminationReadyMadeTemplate>,
    ): List<UltrasoundExaminationReadyMadeTemplate> {
        val query = query ?: return templates
        return templates.filter { template ->
            listOf(
                    localizedExaminationTypeTitle(
                        template,
                    ),
                    template.title,
                    template.content,
                )
                .any {
                    it.contains(
                        query,
                        ignoreCase = true,
                    )
                }
        }
    }

    override fun onReappear() {
        when (state.value) {
            is ReadyMadeTemplateListLoadingState -> loadTemplates()
            else -> Unit
        }
    }

    fun onTapBack() {
        analytics.buttonTapped(
            AnalyticsButton.readyMadeTemplateListBack,
        )
        cancelOperationTask()
        coordinator.pop()
    }

    fun onTapRetry() {
        analytics.buttonTapped(
            AnalyticsButton.readyMadeTemplateListRetry,
        )
        loadTemplates()
    }

    fun onFocusChanged(
        newFocus: ReadyMadeTemplateListFocus?,
    ) {
        focus = newFocus
    }

    fun unfocus() {
        focus = null
    }

    fun onTapTemplate(
        template: UltrasoundExaminationReadyMadeTemplate,
    ) {
        if (isPreviewSnapshot) return
        analytics.buttonTapped(
            AnalyticsButton.readyMadeTemplateListTemplate,
        )
        coordinator.pop()
        arguments.onTemplateSelected(
            template,
        )
    }

    fun examinationTypeTitle(
        template: UltrasoundExaminationReadyMadeTemplate,
    ) =
        localizedExaminationTypeTitle(
            template,
        )

    private fun loadTemplates() {
        if (operationTask != null) return
        emit(
            ReadyMadeTemplateListLoadingState(),
        )
        performLocalOperation(
            execute = {
                container.templateRepository.getReadyMadeTemplates()
            },
            onSuccess = {
                emit(
                    ReadyMadeTemplateListSuccessState(
                        it,
                    ),
                )
            },
            onFailure = { error ->
                emit(
                    ReadyMadeTemplateListErrorState(
                        error,
                    ),
                )
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    private fun localizedExaminationTypeTitle(
        template: UltrasoundExaminationReadyMadeTemplate,
    ) = typesById[template.examinationType]?.title ?: template.examinationType
}
