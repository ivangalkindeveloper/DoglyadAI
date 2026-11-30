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
fun ScanSpeechTranscriptionErrorView(
    toolbarHeight: Dp,
    bottomHeight: Dp,
) {
    val viewModel = LocalScanSpeechViewModel.current
    val theme = DTheme.current
    Box(
        Modifier.fillMaxSize()
            .padding(
                top = toolbarHeight,
                bottom = bottomHeight,
            )
            .padding(
                theme.size.s16,
            ),
        contentAlignment = Alignment.Center,
    ) {
        DText(
            viewModel.l10n[
                    L10NKey
                        .scanSpeechTranscriptionRetainedDescription],
            theme.typography.textSmall,
            theme.color.grayscaleBackgroundWeak,
            TextAlign.Center,
        )
    }
}
