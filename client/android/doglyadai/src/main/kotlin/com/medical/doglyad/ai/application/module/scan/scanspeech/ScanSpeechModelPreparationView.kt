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
fun ScanSpeechModelPreparationView(
    toolbarHeight: Dp,
    bottomHeight: Dp,
) {
    val state by LocalScanSpeechViewModel.current.state.collectAsStateWithLifecycle()
    val preparation =
        when (val current = state) {
            is ScanSpeechModelLoadingState -> current.preparation
            is ScanSpeechModelPreparationErrorState -> DSpeechModelPreparationStatus.Failed
            else -> DSpeechModelPreparationStatus.Ready
        }
    ScanSpeechModelPreparationStatusView(
        preparation,
        toolbarHeight,
        bottomHeight,
    )
}
