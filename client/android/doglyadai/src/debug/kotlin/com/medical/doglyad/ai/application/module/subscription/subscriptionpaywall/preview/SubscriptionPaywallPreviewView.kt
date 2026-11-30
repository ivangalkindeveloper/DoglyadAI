package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.SubscriptionPaywallPreviewFactory

@Composable
fun SubscriptionPaywallPreviewView(
    scenario: SubscriptionPaywallPreviewFactory.Scenario,
    isScrollEnd: Boolean = false,
) {
    val context = LocalContext.current
    val factory = remember {
        SubscriptionPaywallPreviewFactory(
            context,
        )
    }
    val model =
        remember(
            scenario,
        ) {
            factory.makeViewModel(
                scenario,
            )
        }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDPreviewScrollEnd provides isScrollEnd,
        ) {
            Box(
                Modifier.fillMaxSize(),
            ) {
                SubscriptionPaywallScreenView(
                    model,
                )
                when (scenario) {
                    SubscriptionPaywallPreviewFactory.Scenario.failed,
                    SubscriptionPaywallPreviewFactory.Scenario.operationFailed ->
                        Box(
                            Modifier.statusBarsPadding()
                                .padding(
                                    DTheme.current.size.s16,
                                ),
                        ) {
                            DMessageCard(
                                DMessageType.error,
                                model.l10n[
                                        L10NKey
                                            .errorUnknownTitle],
                                model.l10n[
                                        if (
                                            scenario ==
                                                SubscriptionPaywallPreviewFactory.Scenario.failed
                                        )
                                            L10NKey.errorUnknownDescription
                                        else
                                            L10NKey
                                                .subscriptionPurchaseErrorDescription],
                            )
                        }
                    SubscriptionPaywallPreviewFactory.Scenario.completed ->
                        Box(
                            Modifier.statusBarsPadding()
                                .padding(
                                    DTheme.current.size.s16,
                                ),
                        ) {
                            DMessageCard(
                                DMessageType.success,
                                model.l10n[
                                        L10NKey
                                            .subscriptionPaywallPurchaseSuccessTitle],
                                model.l10n[
                                        L10NKey
                                            .subscriptionPaywallPurchaseSuccessDescription],
                            )
                        }
                    else -> Unit
                }
            }
        }
    }
}
