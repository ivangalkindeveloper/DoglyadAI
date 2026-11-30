package com.medical.doglyad.ai.module.about

import androidx.compose.ui.text.*
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

class AboutViewModel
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
    private val openURL: (String) -> Unit,
) :
    DModuleViewModel<AboutStateInterface>(
        AboutDefaultState(),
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
                AnalyticsBottomSheet.about,
            ),
    ) {
    private val contactEmail = container.applicationConfig.contactEmail
    private val version = container.version
    val versionDescription = "${l10n[L10NKey.aboutVersionLabel]}: $version"

    fun onTapBack() {
        coordinator.dismissSheet()
    }

    fun onTapEmail() {
        analytics.buttonTapped(
            AnalyticsButton.aboutEmail,
        )
        openURL(
            "mailto:$contactEmail",
        )
    }

    fun contactAttributedText(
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
                l10n[L10NKey.aboutContactDescription],
            )
            append(
                " ",
            )
            withLink(
                LinkAnnotation.Clickable(
                    "mailto:$contactEmail",
                    TextLinkStyles(
                        SpanStyle(
                            color =
                                theme.color.primaryDefault,
                        ),
                    ),
                ) {
                    onTapEmail()
                },
            ) {
                append(
                    contactEmail,
                )
            }
        }
    }
}
