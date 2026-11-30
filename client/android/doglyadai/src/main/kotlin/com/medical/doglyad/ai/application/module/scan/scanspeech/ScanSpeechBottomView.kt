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
fun ScanSpeechBottomView() {
    val state by LocalScanSpeechViewModel.current.state.collectAsStateWithLifecycle()
    when (val current = state) {
        is ScanSpeechTranscriptionErrorState -> ScanSpeechTranscriptionErrorBottomView()
        is ScanSpeechModelPreparationErrorState ->
            Box(
                Modifier.padding(
                    DTheme.current.size.s16,
                ),
            ) {
                ScanSpeechModelRetryButtonView(
                    DSpeechModelPreparationStatus.Failed,
                )
            }
        is ScanSpeechReadyState,
        is ScanSpeechRecordingPreparationLoadingState,
        is ScanSpeechRecordingState,
        is ScanSpeechTranscriptionLoadingState -> ScanSpeechRecordingBottomView()
        is ScanSpeechReviewTranscriptState,
        is ScanSpeechReviewParsingLoadingState -> ScanSpeechReviewTranscriptBottomView()
        is ScanSpeechReviewProposalState ->
            ScanSpeechReviewProposalBottomView(
                current,
            )
        is ScanSpeechModelLoadingState -> Unit
    }
}
