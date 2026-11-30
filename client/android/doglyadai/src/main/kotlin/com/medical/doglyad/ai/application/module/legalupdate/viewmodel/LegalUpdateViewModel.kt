package com.medical.doglyad.ai.module.legalupdate

import androidx.compose.runtime.*
import androidx.compose.ui.text.*
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.webdocument.WebDocumentArguments
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError

class LegalUpdateViewModel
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
    DModuleViewModel<LegalUpdateStateInterface>(
        LegalUpdateAwaitingAcceptanceState(),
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
                AnalyticsScreen.legalUpdate,
            ),
    ) {
    var isLegalAccepted by
        mutableStateOf(
            false,
        )
        private set

    fun legalAttributedText(
        theme: DTheme,
    ): AnnotatedString = buildAnnotatedString {
        withStyle(
            theme.typography.textSmall
                .toSpanStyle()
                .copy(
                    color = theme.color.grayscaleHeader,
                ),
        ) {
            append(
                l10n[
                    L10NKey.onBoardingLegalAcceptDescription],
            )
            withLink(
                LinkAnnotation.Clickable(
                    AttributedLinks.privacy.name,
                    TextLinkStyles(
                        SpanStyle(
                            color =
                                theme.color.primaryDefault,
                        ),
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
                    AttributedLinks.terms.name,
                    TextLinkStyles(
                        SpanStyle(
                            color =
                                theme.color.primaryDefault,
                        ),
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

    fun onLegalAcceptedChanged(
        isAccepted: Boolean,
    ) {
        analytics.buttonTapped(
            AnalyticsButton.legalUpdateLegalToggle,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.result to
                        AnalyticsValue.Bool(
                            isAccepted,
                        ),
                ),
            ),
        )
        animate { isLegalAccepted = isAccepted }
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
            AnalyticsButton.legalUpdatePrivacyPolicy,
        )
        coordinator.sheet(
            SheetType.webDocument,
            WebDocumentArguments(
                container.applicationConfig.legal
                    .privacyPolicyUrl,
                l10n[L10NKey.privacyPolicyTitle],
            ),
        )
    }

    fun onTapTermsAndConditions() {
        analytics.buttonTapped(
            AnalyticsButton.legalUpdateTermsAndConditions,
        )
        coordinator.sheet(
            SheetType.webDocument,
            WebDocumentArguments(
                container.applicationConfig.legal
                    .termsAndConditionsUrl,
                l10n[L10NKey.termsAndConditionsTitle],
            ),
        )
    }

    fun onTapAccept() {
        if (!isLegalAccepted) return
        analytics.buttonTapped(
            AnalyticsButton.legalUpdateAccept,
        )
        performLocalOperation(
            execute = {
                container.sharedRepository.acceptLegal(
                    container.applicationConfig.legal
                        .legalDate,
                )
            },
            onSuccess = {
                coordinator.root(
                    ScreenType.scan,
                )
            },
            onFailure = { error ->
                emit(
                    LegalUpdateErrorState(
                        error,
                    ),
                )
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    enum class AttributedLinks {
        privacy,
        terms,
    }
}
