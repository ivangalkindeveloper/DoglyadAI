package com.medical.doglyad.ai.module.scanspeech

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.speech.*
import com.medical.doglyad.ai.ui.*

@Composable
fun ScanSpeechReviewProposalBottomView(
    state: ScanSpeechReviewProposalState,
) {
    val viewModel = LocalScanSpeechViewModel.current
    Column(
        Modifier.padding(
            DTheme.current.size.s16,
        ),
        verticalArrangement =
            Arrangement.spacedBy(
                DTheme.current.size.s16,
            ),
    ) {
        if (state.selectedFieldIds.isNotEmpty()) {
            DButton(
                title =
                    viewModel.l10n[
                            L10NKey
                                .scanSpeechProposalApplyButton],
                action = viewModel::onTapApplySelected,
                accessibilityIdentifier = "scanSpeech.apply",
            )
        }
        DButton(
            title =
                viewModel.l10n[
                        L10NKey
                            .scanSpeechProposalBackButton],
            action = viewModel::onTapBackToTranscript,
            style = DButtonStyleType.textWeak,
        )
    }
}
