package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.SubscriptionManagePreviewFactory

@Composable
fun SubscriptionManagePreviewView(
    scenario: SubscriptionManagePreviewFactory.Scenario,
    isScrollEnd: Boolean = false,
) {
    val context = LocalContext.current
    val factory = remember {
        SubscriptionManagePreviewFactory(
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
                SubscriptionManageScreenView(
                    model,
                )
                val message =
                    when (scenario) {
                        SubscriptionManagePreviewFactory.Scenario.failed ->
                            Triple(
                                DMessageType.error,
                                L10NKey.errorUnknownTitle,
                                L10NKey
                                    .errorUnknownDescription,
                            )
                        SubscriptionManagePreviewFactory.Scenario.autoRenewalDisabledSuccess ->
                            Triple(
                                DMessageType.success,
                                L10NKey
                                    .subscriptionAutoRenewalDisablingSuccessTitle,
                                L10NKey
                                    .subscriptionAutoRenewalDisablingSuccessDescription,
                            )
                        SubscriptionManagePreviewFactory.Scenario.recoveredAccess ->
                            Triple(
                                DMessageType.success,
                                L10NKey
                                    .subscriptionRecoverySuccessTitle,
                                L10NKey
                                    .subscriptionRecoverySuccessDescription,
                            )
                        SubscriptionManagePreviewFactory.Scenario.purchaseCompletedSuccess ->
                            Triple(
                                DMessageType.success,
                                L10NKey
                                    .subscriptionPaywallPurchaseSuccessTitle,
                                L10NKey
                                    .subscriptionPaywallPurchaseSuccessDescription,
                            )
                        else -> null
                    }
                if (message != null)
                    Box(
                        Modifier.statusBarsPadding()
                            .padding(
                                DTheme.current.size.s16,
                            ),
                    ) {
                        DMessageCard(
                            message.first,
                            model.l10n[message.second],
                            model.l10n[message.third],
                        )
                    }
            }
        }
    }
}
