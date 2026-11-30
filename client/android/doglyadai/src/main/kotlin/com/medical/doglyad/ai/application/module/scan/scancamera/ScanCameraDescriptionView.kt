package com.medical.doglyad.ai.module.scancamera

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun ScanCameraDescriptionView() {
    val viewModel = LocalScanCameraViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    when (state) {
        is ScanCameraReadyState,
        is ScanCameraCaptureLoadingState ->
            DText(
                viewModel.l10n[
                        L10NKey.scanCaptureDescription],
                font = theme.typography.textSmall,
                color = theme.color.grayscaleLine,
                alignment = TextAlign.Center,
                modifier =
                    Modifier.fillMaxWidth()
                        .padding(
                            horizontal =
                                theme.size.adaptiveCornerRadius /
                                    2,
                        ),
            )
        else -> Unit
    }
}
