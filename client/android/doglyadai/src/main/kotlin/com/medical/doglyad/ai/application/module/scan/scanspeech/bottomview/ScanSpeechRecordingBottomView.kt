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
fun ScanSpeechRecordingBottomView() {
    val viewModel = LocalScanSpeechViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val (title, isProcessing, image) =
        when (state) {
            is ScanSpeechReadyState ->
                Triple(
                    L10NKey.scanSpeechRecordingStartButton,
                    false,
                    com.medical.doglyad.ai.ui.R.drawable.play,
                )
            is ScanSpeechRecordingPreparationLoadingState,
            is ScanSpeechTranscriptionLoadingState ->
                Triple(
                    L10NKey.scanSpeechRecordingParseButton,
                    true,
                    com.medical.doglyad.ai.ui.R.drawable
                        .check,
                )
            else ->
                Triple(
                    L10NKey.scanSpeechRecordingParseButton,
                    false,
                    com.medical.doglyad.ai.ui.R.drawable
                        .check,
                )
        }
    Box(
        Modifier.padding(
            DTheme.current.size.s16,
        ),
    ) {
        DButton(
            title = viewModel.l10n[title],
            action = viewModel::onTapSpeech,
            image = image,
            isLoading = isProcessing,
            accessibilityIdentifier = "scanSpeech.record",
        )
    }
}
