package com.medical.doglyad.ai.module.templatelist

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

class TemplateListViewModel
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
) :
    DModuleViewModel<TemplateListStateInterface>(
        TemplateListInitialState(),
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
                AnalyticsScreen.templateList,
            ),
    ) {

    override fun onInit() = loadTemplates()

    override fun onReappear() = loadTemplates()

    fun onTapRetry() = loadTemplates()

    fun onTapBack() {
        analytics.buttonTapped(
            AnalyticsButton.templateListBack,
        )
        cancelOperationTask()
        coordinator.pop()
    }

    fun onTapAdd() {
        analytics.buttonTapped(
            AnalyticsButton.templateListAdd,
        )
        coordinator.screen(
            ScreenType.templateAdd,
            com.medical.doglyad.ai.module.templateadd
                .TemplateAddArguments(
                    onTemplatesChanged = ::loadTemplates,
                ),
        )
    }

    fun onTapTemplate(
        template: UltrasoundExaminationTemplate,
    ) {
        analytics.buttonTapped(
            AnalyticsButton.templateListTemplate,
        )
        coordinator.screen(
            ScreenType.templateEdit,
            com.medical.doglyad.ai.module.templateedit
                .TemplateEditArguments(
                    template.id,
                    ::loadTemplates,
                ),
        )
    }

    private fun loadTemplates() {
        cancelOperationTask()
        performLocalOperation(
            execute = {
                container.templateRepository.getTemplates(
                    container.ultrasoundExaminationTypesById,
                )
            },
            onSuccess = { templates ->
                emit(
                    if (templates.isEmpty()) TemplateListEmptyState()
                    else
                        TemplateListContentState(
                            templates,
                        ),
                )
            },
            onFailure = { error ->
                when (state.value) {
                    is TemplateListContentState -> Unit
                    else ->
                        emit(
                            TemplateListErrorState(
                                error,
                            ),
                        )
                }
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }
}
