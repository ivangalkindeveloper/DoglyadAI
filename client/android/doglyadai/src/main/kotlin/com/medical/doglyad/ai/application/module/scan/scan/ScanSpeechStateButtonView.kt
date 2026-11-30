package com.medical.doglyad.ai.module.scan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.R

@Composable
fun ScanSpeechStateButtonView() {
    val viewModel = LocalScanViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isVisible =
        when (state) {
            is ScanGenerationLoadingState -> false
            else -> true
        }
    DAnimatedVisibility(
        isVisible,
        viewModel.animation,
        DTransition.moveBottom,
    ) {
        Box(
            Modifier.padding(
                bottom = DTheme.current.size.s8,
            ),
        ) {
            DButton(
                title = viewModel.l10n[L10NKey.buttonSpeech],
                action = viewModel::onTapSpeech,
                image = R.drawable.microphone,
                badge = viewModel.speechButtonBadge,
                style = DButtonStyleType.primaryChip,
                accessibilityIdentifier = "scan.speech",
            )
        }
    }
}
