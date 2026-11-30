package com.medical.doglyad.ai.module.worksettings

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DMessager

class WorkSettingsViewModel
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
    getInitialEmail: () -> String?,
    getInitialIsNeedPatientConsent: () -> Boolean,
    getInitialIsRecommendationsIncluded: () -> Boolean,
    getInitialIsPhotoRemarks: () -> Boolean,
    getInitialIsDescriptionRemarks: () -> Boolean,
    private val onSaved:
        suspend (
            String?, Boolean, Boolean, Boolean, Boolean,
        ) -> Unit,
) :
    DModuleViewModel<WorkSettingsStateInterface>(
        WorkSettingsInitialState(),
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
                AnalyticsScreen.workSettings,
            ),
    ),
    DTextFieldFocusValidatingInterface<WorkSettingsFocus> {
    var focus by
        mutableStateOf<WorkSettingsFocus?>(
            null,
        )
        private set

    var isNeedPatientConsent by
        mutableStateOf(
            getInitialIsNeedPatientConsent(),
        )
        private set

    var isRecommendationsIncluded by
        mutableStateOf(
            getInitialIsRecommendationsIncluded(),
        )
        private set

    var isPhotoRemarks by
        mutableStateOf(
            getInitialIsPhotoRemarks(),
        )
        private set

    var isDescriptionRemarks by
        mutableStateOf(
            getInitialIsDescriptionRemarks(),
        )
        private set

    val emailTextController =
        DTextFieldController(
            formatters =
                listOf(
                    DTextFieldEmailFormatter(),
                    DTextFieldMaxLengthFormatter(
                        container.applicationConfig.workSettings
                            .emailMaxLength,
                    ),
                ),
            validators =
                listOf(
                    DTextFieldEmailValidator(
                        l10n[
                            L10NKey
                                .errorInvalidEmailDescription],
                    ),
                    DTextFieldLengthValidator(
                        0..container.applicationConfig.workSettings
                                .emailMaxLength,
                        l10n.text(
                            L10NKey
                                .errorFieldLengthExceededDescription,
                            mapOf(
                                L10NParameter.maxLength to
                                    container.applicationConfig.workSettings.emailMaxLength
                                        .toString(),
                            ),
                        ),
                    ),
                ),
        )

    init {
        emailTextController.restoreText(
            getInitialEmail().orEmpty(),
        )
    }

    override val focusList: List<DTextFieldFocusValidationItem<WorkSettingsFocus>>
        get() =
            listOf(
                DTextFieldFocusValidationItem(
                    WorkSettingsFocus.email,
                    emailTextController,
                ),
            )

    fun onTapBack() {
        analytics.buttonTapped(
            AnalyticsButton.workSettingsBack,
        )
        cancelOperationTask()
        coordinator.pop()
    }

    fun onFocusChanged(
        newFocus: WorkSettingsFocus?,
    ) {
        focus = newFocus
    }

    fun unfocus() {
        focus = null
    }

    fun onSubmit() {
        analytics.buttonTapped(
            AnalyticsButton.workSettingsSubmit,
        )
        unfocus()
    }

    fun togglePatientConsent() {
        isNeedPatientConsent = !isNeedPatientConsent
    }

    fun toggleRecommendationsIncluded() {
        isRecommendationsIncluded = !isRecommendationsIncluded
    }

    fun togglePhotoRemarks() {
        isPhotoRemarks = !isPhotoRemarks
    }

    fun toggleDescriptionRemarks() {
        isDescriptionRemarks = !isDescriptionRemarks
    }

    fun onTapSave() {
        analytics.buttonTapped(
            AnalyticsButton.workSettingsSave,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.hasCurrentValue to
                        AnalyticsValue.Bool(
                            emailTextController.value != null,
                        ),
                ),
            ),
        )
        val invalidFocus = firstInvalidFocus()
        if (invalidFocus != null) {
            onFocusChanged(
                invalidFocus,
            )
            return
        }
        unfocus()
        val email = emailTextController.value
        val isNeedPatientConsent = isNeedPatientConsent
        val isRecommendationsIncluded = isRecommendationsIncluded
        val isPhotoRemarks = isPhotoRemarks
        val isDescriptionRemarks = isDescriptionRemarks
        performLocalOperation(
            execute = {
                onSaved(
                    email,
                    isNeedPatientConsent,
                    isRecommendationsIncluded,
                    isPhotoRemarks,
                    isDescriptionRemarks,
                )
            },
            onSuccess = {
                messager.show(
                    com.medical.doglyad.ai.ui.DMessageType
                        .success,
                    l10n[
                        L10NKey
                            .workSettingsSavedSuccessMessageTitle],
                    l10n[
                        L10NKey
                            .workSettingsSavedSuccessMessageDescription],
                )
                if (
                    emailTextController.value == email &&
                        this.isNeedPatientConsent == isNeedPatientConsent &&
                        this.isRecommendationsIncluded == isRecommendationsIncluded &&
                        this.isPhotoRemarks == isPhotoRemarks &&
                        this.isDescriptionRemarks == isDescriptionRemarks
                )
                    coordinator.pop()
            },
            onFailure = { error ->
                emit(
                    WorkSettingsErrorState(
                        error,
                    ),
                )
                messager.show(
                    com.medical.doglyad.ai.ui.DMessageType
                        .error,
                    l10n[L10NKey.errorUnknownTitle],
                    l10n[L10NKey.errorUnknownDescription],
                )
            },
        )
    }
}
