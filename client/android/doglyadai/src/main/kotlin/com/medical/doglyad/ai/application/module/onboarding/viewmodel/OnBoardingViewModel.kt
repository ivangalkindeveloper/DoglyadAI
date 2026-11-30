package com.medical.doglyad.ai.module.onboarding

import androidx.compose.ui.text.*
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.selectultrasoundexaminationtype.SelectUltrasoundExaminationTypeArguments
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.ui.DTheme
import com.medical.doglyad.ai.utility.extension.showUnknownError
import kotlinx.coroutines.*

class OnBoardingViewModel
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
) :
    DModuleViewModel<OnBoardingStateInterface>(
        OnBoardingInitialState(),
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
                AnalyticsScreen.onBoarding,
            ),
    ) {

    fun onLegalAcceptedChanged(
        isAccepted: Boolean,
    ) {
        analytics.buttonTapped(
            AnalyticsButton.onboardingLegalToggle,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.result to
                        AnalyticsValue.Bool(
                            isAccepted,
                        ),
                ),
            ),
        )
        val current = state.value as? OnBoardingLegalState ?: return
        emit(
            current.copy(
                isLegalAccepted = isAccepted,
            ),
        )
    }

    fun legalAttributedText(
        theme: DTheme,
    ): AnnotatedString = buildAnnotatedString {
        withStyle(
            theme.typography.textSmall
                .copy(
                    color = theme.color.grayscaleHeader,
                )
                .toSpanStyle(),
        ) {
            append(
                l10n[
                    L10NKey.onBoardingLegalAcceptDescription],
            )
            withLink(
                LinkAnnotation.Clickable(
                    "privacy",
                    TextLinkStyles(
                        theme.typography.textSmall
                            .copy(
                                color =
                                    theme.color
                                        .primaryDefault,
                            )
                            .toSpanStyle(),
                    ),
                ) {
                    onLegalAttributedEnvironment(
                        AttributedLinks.privacy.name,
                    )
                },
            ) {
                append(
                    l10n[
                        L10NKey.onBoardingPrivacyPolicyLabel],
                )
            }
            append(
                l10n[
                    L10NKey
                        .onBoardingLegalAcceptAndDescription],
            )
            withLink(
                LinkAnnotation.Clickable(
                    "terms",
                    TextLinkStyles(
                        theme.typography.textSmall
                            .copy(
                                color =
                                    theme.color
                                        .primaryDefault,
                            )
                            .toSpanStyle(),
                    ),
                ) {
                    onLegalAttributedEnvironment(
                        AttributedLinks.terms.name,
                    )
                },
            ) {
                append(
                    l10n[
                        L10NKey
                            .onBoardingTermsAndConditionsLabel],
                )
            }
        }
    }

    fun onLegalAttributedEnvironment(
        url: String,
    ): Boolean =
        when (url) {
            AttributedLinks.privacy.name -> {
                onTapPrivacyPolicy()
                true
            }
            AttributedLinks.terms.name -> {
                onTapTermsAndConditions()
                true
            }
            else -> false
        }

    fun onTapPrivacyPolicy() {
        analytics.buttonTapped(
            AnalyticsButton.onboardingPrivacyPolicy,
        )
        coordinator.sheet(
            SheetType.webDocument,
            com.medical.doglyad.ai.module.webdocument
                .WebDocumentArguments(
                    container.applicationConfig.legal
                        .privacyPolicyUrl,
                    l10n[L10NKey.privacyPolicyTitle],
                ),
        )
    }

    fun onTapTermsAndConditions() {
        analytics.buttonTapped(
            AnalyticsButton.onboardingTermsAndConditions,
        )
        coordinator.sheet(
            SheetType.webDocument,
            com.medical.doglyad.ai.module.webdocument
                .WebDocumentArguments(
                    container.applicationConfig.legal
                        .termsAndConditionsUrl,
                    l10n[L10NKey.termsAndConditionsTitle],
                ),
        )
    }

    fun onPressedBack() {
        analytics.buttonTapped(
            AnalyticsButton.onboardingBack,
            AnalyticsParameters.onboardingPage(
                state.value.index,
            ),
        )
        when (state.value) {
            is OnBoardingInitialState -> Unit
            is OnBoardingSecondState ->
                emit(
                    OnBoardingInitialState(),
                )
            is OnBoardingLegalState ->
                emit(
                    OnBoardingSecondState(),
                )
            is OnBoardingExaminationTypeState ->
                emit(
                    OnBoardingLegalState(),
                )
            is OnBoardingFinalState,
            is OnBoardingErrorState ->
                emit(
                    OnBoardingExaminationTypeState(),
                )
            is OnBoardingLoadingState -> {
                cancelOperationTask()
                emit(
                    OnBoardingExaminationTypeState(),
                )
            }
        }
    }

    enum class AttributedLinks {
        privacy,
        terms,
    }

    fun onPressedNext() {
        analytics.buttonTapped(
            AnalyticsButton.onboardingPrimary,
            AnalyticsParameters.onboardingPage(
                state.value.index,
            ),
        )
        when (val current = state.value) {
            is OnBoardingInitialState ->
                emit(
                    OnBoardingSecondState(),
                )
            is OnBoardingSecondState ->
                emit(
                    OnBoardingLegalState(),
                )
            is OnBoardingLegalState ->
                if (current.isLegalAccepted)
                    emit(
                        OnBoardingExaminationTypeState(),
                    )
            is OnBoardingExaminationTypeState ->
                coordinator.sheet(
                    SheetType
                        .selectUltrasoundExaminationType,
                    SelectUltrasoundExaminationTypeArguments(
                        currentValue = null,
                    ) { type ->
                        container.ultrasoundReportRepository
                            .setSelectedExaminationTypeId(
                                type.id,
                            )
                        currentCoroutineContext().ensureActive()
                        if (state.value === current)
                            emit(
                                OnBoardingFinalState(),
                            )
                    },
                )
            is OnBoardingFinalState,
            is OnBoardingErrorState -> completeOnBoarding()
            is OnBoardingLoadingState -> Unit
        }
    }

    private fun completeOnBoarding() {
        if (operationTask?.isActive == true) return
        val loading = OnBoardingLoadingState()
        emit(
            loading,
        )
        operationTask =
            handler.handle(
                execute = {
                    container.sharedRepository.acceptLegal(
                        container.applicationConfig.legal
                            .legalDate,
                    )
                    currentCoroutineContext().ensureActive()
                    container.sharedRepository
                        .setOnBoardingCompleted(
                            true,
                        )
                    currentCoroutineContext().ensureActive()
                    if (state.value === loading) coordinator.navigateAfterOnBoarding()
                },
                onMainApiError = {
                    onCompletionFailed(
                        it,
                        loading,
                    )
                },
                onMainConnectionError = {
                    onCompletionFailed(
                        it,
                        loading,
                    )
                },
                onMainUnknownError = {
                    onCompletionFailed(
                        it,
                        loading,
                    )
                },
            )
    }

    private fun onCompletionFailed(
        error: Throwable,
        loading: OnBoardingLoadingState,
    ) {
        if (state.value !== loading || operationTask?.isCancelled == true) return
        emit(
            OnBoardingErrorState(
                error,
            ),
        )
        messager.showUnknownError(
            l10n,
        )
    }
}
