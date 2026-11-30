package com.medical.doglyad.ai.module.subscriptionrecovery

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun SubscriptionRecoveryPreviewView(
    state: SubscriptionRecoveryStateInterface,
    isErrorPresented: Boolean = false,
    isNoActivePresented: Boolean = false,
    input: String = "",
    isScrollEnd: Boolean = false,
) {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    val model =
        remember(
            state,
        ) {
            SubscriptionRecoveryViewModel(
                    arguments =
                        SubscriptionRecoveryArguments(),
                    container = factory.container,
                    router = factory.router,
                    messager = factory.messager,
                    getSettingsAI = factory.getSettingsAI,
                    getSubscriptionStatus =
                        factory.getSubscriptionStatus,
                    observeSubscriptionStatus =
                        factory.observeSubscriptionStatus,
                    onSubscriptionStatusUpdated =
                        factory.onSubscriptionStatusUpdated,
                    onRefreshSubscriptionStatus =
                        factory.onRefreshSubscriptionStatus,
                    recover = factory.onRecover,
                )
                .apply {
                    recoveryTextController.setText(
                        input,
                    )
                    preparePreview(
                        state,
                    )
                }
        }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDPreviewScrollEnd provides isScrollEnd,
        ) {
            Box(
                Modifier.fillMaxSize(),
            ) {
                SubscriptionRecoveryScreenView(
                    model,
                )
                if (isErrorPresented || isNoActivePresented)
                    Box(
                        Modifier.statusBarsPadding()
                            .padding(
                                DTheme.current.size.s16,
                            ),
                    ) {
                        DMessageCard(
                            DMessageType.error,
                            model.l10n[
                                    if (isNoActivePresented)
                                        L10NKey.subscriptionRecoveryNoActiveTitle
                                    else
                                        L10NKey
                                            .errorUnknownTitle],
                            model.l10n[
                                    if (isNoActivePresented)
                                        L10NKey.subscriptionRecoveryNoActiveDescription
                                    else
                                        L10NKey
                                            .errorUnknownDescription],
                        )
                    }
            }
        }
    }
}
