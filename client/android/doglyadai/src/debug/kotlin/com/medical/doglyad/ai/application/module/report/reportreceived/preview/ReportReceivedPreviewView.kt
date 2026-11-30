package com.medical.doglyad.ai.module.reportreceived

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.*

@Composable
fun ReportReceivedPreviewView(
    scenario: ReportReceivedPreviewFactory.Scenario,
    isScrollEnd: Boolean = false,
) {
    val context = LocalContext.current
    val factory =
        remember(
            scenario,
        ) {
            ModulePreviewFactory(
                context,
                userEmail =
                    if (scenario == ReportReceivedPreviewFactory.Scenario.withoutEmail) null
                    else
                        "doctor.with.long.address@example.com",
            )
        }
    val model =
        remember(
            scenario,
        ) {
            ReportReceivedPreviewFactory.makeViewModel(
                scenario,
                factory,
            )
        }
    LaunchedEffect(
        model,
    ) {
        if (scenario == ReportReceivedPreviewFactory.Scenario.deliveryFailed)
            factory.messager.show(
                DMessageType.error,
                factory.l10n[L10NKey.errorUnknownTitle],
                factory.l10n[L10NKey.errorUnknownDescription],
            )
    }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDPreviewScrollEnd provides isScrollEnd,
            LocalDMessager provides factory.messager,
        ) {
            DMaterialSource(
                Modifier.fillMaxSize(),
            ) {
                DCardBackground(
                    cornerRadius = 0.dp,
                    color = Color.Black,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            ReportReceivedBottomSheetView(
                model,
            )
        }
    }
}
