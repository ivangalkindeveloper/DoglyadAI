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
fun ScanSpeechAudioMeterView() {
    val controller = LocalScanSpeechViewModel.current.speechController
    if (controller != null) {
        val level by controller.audioMeter.collectAsStateWithLifecycle()
        DAudioMeter(
            level,
        )
    } else {
        DAudioMeter(
            0f,
        )
    }
}
