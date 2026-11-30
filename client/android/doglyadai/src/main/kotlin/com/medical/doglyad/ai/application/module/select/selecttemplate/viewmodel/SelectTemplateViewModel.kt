package com.medical.doglyad.ai.module.selecttemplate

import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.domain.UltrasoundExaminationTemplate
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError

class SelectTemplateViewModel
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
    private val arguments: SelectTemplateArguments,
) :
    DModuleViewModel<SelectTemplateContentState>(
        SelectTemplateContentState(
            arguments.templates,
            arguments.currentValue?.id,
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
                AnalyticsBottomSheet.selectTemplate,
            ),
        analyticsParameters =
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.hasCurrentValue to
                        AnalyticsValue.Bool(
                            arguments.currentValue != null,
                        ),
                ),
            ),
    ) {

    fun onTapBack() = coordinator.dismissSheet()

    fun onTemplateTap(
        template: UltrasoundExaminationTemplate,
    ) {
        analytics.buttonTapped(
            AnalyticsButton.selectTemplate,
        )
        performLocalOperation(
            execute = {
                arguments.onSelected(
                    template,
                )
            },
            onSuccess = {
                emit(
                    state.value.copy(
                        currentTemplateID = template.id,
                    ),
                )
                coordinator.dismissSheet()
            },
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }
}
