package com.medical.doglyad.ai.module.history

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.HistoryPreviewFactory

@Composable
fun HistoryPreviewView(
    scenario: HistoryPreviewFactory.Scenario,
    isScrollEnd: Boolean = false,
) {
    val context = LocalContext.current
    val factory = remember {
        HistoryPreviewFactory(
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
                HistoryScreenView(
                    model,
                )
                when (scenario) {
                    HistoryPreviewFactory.Scenario.failed,
                    HistoryPreviewFactory.Scenario.nextPageFailed ->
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
                                        L10NKey
                                            .errorUnknownDescription],
                            )
                        }
                    else -> Unit
                }
            }
        }
    }
}
