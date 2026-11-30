package com.medical.doglyad.ai.module.legalupdate

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun LegalUpdatePreviewView(
    state: LegalUpdateStateInterface,
    isLegalAccepted: Boolean = false,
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
            isLegalAccepted,
        ) {
            LegalUpdateViewModel(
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
                )
                .apply {
                    onLegalAcceptedChanged(
                        isLegalAccepted,
                    )
                    preparePreview(
                        state,
                    )
                }
        }
    DThemeWrapperModifier {
        Box(
            Modifier.fillMaxSize(),
        ) {
            LegalUpdateScreenView(
                model,
            )
            when (state) {
                is LegalUpdateErrorState ->
                    Box(
                        Modifier.statusBarsPadding()
                            .padding(
                                DTheme.current.size.s16,
                            ),
                    ) {
                        DMessageCard(
                            DMessageType.error,
                            factory.l10n[
                                    L10NKey
                                        .errorUnknownTitle],
                            factory.l10n[
                                    L10NKey
                                        .errorUnknownDescription],
                        )
                    }
                is LegalUpdateAwaitingAcceptanceState -> Unit
            }
        }
    }
}
