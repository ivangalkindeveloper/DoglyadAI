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
fun ScanSpeechReviewProposalView(
    state: ScanSpeechReviewProposalState,
    toolbarHeight: Dp,
    bottomHeight: Dp,
) {
    val viewModel = LocalScanSpeechViewModel.current
    val theme = DTheme.current
    DScrollVStack(
        spacing = theme.size.s4,
        padding =
            PaddingValues(
                start = theme.size.s16,
                end = theme.size.s16,
                top = toolbarHeight + theme.size.s16,
                bottom = bottomHeight + theme.size.s16,
            ),
        content = {
            DText(
                if (state.reviewProposals.isEmpty())
                    viewModel.l10n[L10NKey.scanSpeechProposalNoFieldsDescription]
                else viewModel.proposalInstructions,
                theme.typography.textSmall,
                theme.color.grayscaleBackgroundWeak,
                modifier =
                    Modifier.padding(
                        bottom = theme.size.s8,
                    ),
            )
            state.reviewProposals.forEach { proposal ->
                key(
                    proposal.id,
                ) {
                    ScanSpeechProposalCardView(
                        state,
                        proposal,
                    )
                }
            }
        },
    )
}
