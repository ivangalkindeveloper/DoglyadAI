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

@Composable
fun ScanBottomView() {
    val viewModel = LocalScanViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    val isProcessing =
        when (state) {
            is ScanGenerationLoadingState -> true
            else -> false
        }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ScanSpeechButtonView()
        Box {
            DCardBackground(
                theme.size.adaptiveCornerRadius,
                material = DMaterial.ultraThinMaterial,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                Modifier.padding(
                        theme.size.s16,
                    )
                    .navigationBarsPadding(),
            ) {
                DButton(
                    title =
                        viewModel.l10n[
                                L10NKey
                                    .buttonGenerateProtocol],
                    action = viewModel::onTapScan,
                    isLoading = isProcessing,
                    accessibilityIdentifier = "scan.generate",
                )
            }
        }
    }
}
