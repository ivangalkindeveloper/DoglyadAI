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
fun ScanSpeechContentStateView(
    toolbarHeight: Dp,
    bottomHeight: Dp,
    isTranscriptFocused: MutableState<Boolean?>,
) {
    val state by LocalScanSpeechViewModel.current.state.collectAsStateWithLifecycle()
    when (val current = state) {
        is ScanSpeechTranscriptionErrorState ->
            ScanSpeechTranscriptionErrorView(
                toolbarHeight,
                bottomHeight,
            )
        is ScanSpeechModelLoadingState,
        is ScanSpeechModelPreparationErrorState ->
            ScanSpeechModelPreparationView(
                toolbarHeight,
                bottomHeight,
            )
        is ScanSpeechReadyState,
        is ScanSpeechRecordingPreparationLoadingState,
        is ScanSpeechRecordingState,
        is ScanSpeechTranscriptionLoadingState ->
            ScanSpeechRecordingView(
                toolbarHeight,
                bottomHeight,
            )
        is ScanSpeechReviewTranscriptState,
        is ScanSpeechReviewParsingLoadingState ->
            ScanSpeechReviewTranscriptView(
                isTranscriptFocused,
                toolbarHeight,
                bottomHeight,
            )
        is ScanSpeechReviewProposalState ->
            ScanSpeechReviewProposalView(
                current,
                toolbarHeight,
                bottomHeight,
            )
    }
}
