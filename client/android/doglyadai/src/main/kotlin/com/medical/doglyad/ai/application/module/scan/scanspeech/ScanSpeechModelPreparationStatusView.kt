package com.medical.doglyad.ai.module.scanspeech

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.speech.*
import com.medical.doglyad.ai.ui.*

@Composable
fun ScanSpeechModelPreparationStatusView(
    preparation: DSpeechModelPreparationStatus,
    toolbarHeight: Dp,
    bottomHeight: Dp,
) {
    val viewModel = LocalScanSpeechViewModel.current
    val theme = DTheme.current
    val (descriptionKey, progress) =
        when (preparation) {
            DSpeechModelPreparationStatus.Checking ->
                L10NKey.scanSpeechModelCheckingDescription to 0.0
            is DSpeechModelPreparationStatus.Downloading ->
                L10NKey.scanSpeechModelDownloadDescription to (preparation.progress ?: 0.0)
            DSpeechModelPreparationStatus.Loading ->
                L10NKey.scanSpeechModelLoadingDescription to 1.0
            DSpeechModelPreparationStatus.Failed ->
                L10NKey.scanSpeechModelLoadFailedDescription to null
            DSpeechModelPreparationStatus.Ready -> null to null
        }
    Column(
        Modifier.fillMaxSize()
            .padding(
                top = toolbarHeight,
                bottom = bottomHeight,
            )
            .padding(
                theme.size.s16,
            ),
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s16,
                Alignment.CenterVertically,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (descriptionKey != null) {
            DText(
                viewModel.l10n[descriptionKey],
                theme.typography.textSmall,
                theme.color.grayscaleBackgroundWeak,
                TextAlign.Center,
            )
        }
        if (progress != null) {
            DText(
                "${(progress * 100).toInt()}%",
                theme.typography.linkSmall,
                theme.color.grayscaleBackgroundWeak,
                TextAlign.Center,
            )
            Box(
                Modifier.dShimmer(),
            ) {
                DProgress(
                    progress,
                )
            }
        }
    }
}
