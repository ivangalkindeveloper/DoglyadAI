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
fun ScanSpeechRecordingView(
    toolbarHeight: Dp,
    bottomHeight: Dp,
) {
    val viewModel = LocalScanSpeechViewModel.current
    val theme = DTheme.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val (description, isInstructionVisible) =
        when (state) {
            is ScanSpeechRecordingPreparationLoadingState ->
                L10NKey.scanSpeechProcessPreparingDescription to false
            is ScanSpeechTranscriptionLoadingState ->
                L10NKey.scanSpeechProcessTranscribingDescription to false
            is ScanSpeechRecordingState -> null to false
            else -> null to true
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
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        ScanSpeechRecordingMeterView()
        DAnimatedContent(
            description to isInstructionVisible,
            viewModel.animation,
            contentKey = { it.first },
        ) { (description, isInstructionVisible) ->
            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally,
            ) {
                if (description != null) {
                    DText(
                        viewModel.l10n[description],
                        theme.typography.textSmall,
                        theme.color.grayscaleBackgroundWeak,
                        TextAlign.Center,
                        modifier =
                            Modifier.padding(
                                    horizontal =
                                        theme.size.s16,
                                )
                                .padding(
                                    bottom = theme.size.s8,
                                ),
                    )
                } else {
                    if (isInstructionVisible) {
                        DText(
                            viewModel.l10n[
                                    L10NKey
                                        .scanSpeechProcessDescription],
                            theme.typography.textSmall,
                            theme.color
                                .grayscaleBackgroundWeak,
                            TextAlign.Center,
                            modifier =
                                Modifier.padding(
                                        horizontal =
                                            theme.size.s16,
                                    )
                                    .padding(
                                        bottom =
                                            theme.size.s8,
                                    ),
                        )
                    }
                    DText(
                        viewModel.l10n[
                                L10NKey
                                    .scanSpeechProcessSpeechDescription],
                        theme.typography.textSmall,
                        theme.color.grayscaleBackgroundWeak,
                        TextAlign.Center,
                        modifier =
                            Modifier.padding(
                                horizontal = theme.size.s16,
                            ),
                    )
                }
            }
        }
    }
}
