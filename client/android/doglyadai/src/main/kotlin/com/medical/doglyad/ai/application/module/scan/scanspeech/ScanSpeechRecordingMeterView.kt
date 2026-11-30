package com.medical.doglyad.ai.module.scanspeech

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.speech.*
import com.medical.doglyad.ai.ui.*

@Composable
fun ScanSpeechRecordingMeterView() {
    val viewModel = LocalScanSpeechViewModel.current
    val theme = DTheme.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (state) {
        is ScanSpeechRecordingState -> {
            val controller = viewModel.speechController
            if (controller != null) {
                val text by controller.text.collectAsStateWithLifecycle()
                text?.let {
                    DText(
                        it,
                        theme.typography.linkSmall,
                        theme.color.grayscaleBackgroundWeak,
                        TextAlign.Center,
                        maxLines = 1,
                        overflow =
                            TextOverflow.StartEllipsis,
                        modifier =
                            Modifier.padding(
                                    horizontal =
                                        theme.size.s32,
                                )
                                .padding(
                                    bottom = theme.size.s8,
                                ),
                    )
                }
            }
            Box(
                Modifier.padding(
                    bottom = theme.size.s16,
                ),
            ) {
                ScanSpeechAudioMeterView()
            }
        }
        else -> Unit
    }
}
