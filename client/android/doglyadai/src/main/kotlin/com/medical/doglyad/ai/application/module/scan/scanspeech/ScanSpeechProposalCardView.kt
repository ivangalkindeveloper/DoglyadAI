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
fun ScanSpeechProposalCardView(
    state: ScanSpeechReviewProposalState,
    proposal:
        com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundVoiceFieldProposal,
) {
    val viewModel = LocalScanSpeechViewModel.current
    val theme = DTheme.current
    val isSelected = proposal.id in state.selectedFieldIds
    val warnings =
        if (proposal.warnings.isEmpty())
            listOf(
                viewModel.l10n[
                        L10NKey
                            .scanSpeechProposalNeedsReviewLabel],
            )
        else
            proposal.warnings.map(
                viewModel::warningText,
            )
    DTextButton(
        action = {
            viewModel.onTapProposal(
                proposal.id,
            )
        },
        content = {
            Box {
                DCardBackground(
                    cornerRadius =
                        theme.size.cardCornerRadius,
                    color = theme.color.grayscaleHeader,
                    modifier = Modifier.matchParentSize(),
                )
                Row(
                    Modifier.fillMaxWidth()
                        .padding(
                            theme.size.s16,
                        ),
                    horizontalArrangement =
                        Arrangement.spacedBy(
                            theme.size.s12,
                        ),
                    verticalAlignment = Alignment.Top,
                ) {
                    DCheckbox(
                        isChecked = isSelected,
                        onCheckedChange = {
                            viewModel.onTapProposal(
                                proposal.id,
                            )
                        },
                    )
                    Column(
                        Modifier.weight(
                            1f,
                        ),
                        verticalArrangement =
                            Arrangement.spacedBy(
                                theme.size.s8,
                            ),
                    ) {
                        DText(
                            viewModel.fieldTitle(
                                proposal.id,
                            ),
                            theme.typography.linkSmall,
                            theme.color
                                .grayscaleBackgroundWeak,
                        )
                        DText(
                            viewModel.proposedValue(
                                proposal.value,
                            ),
                            theme.typography.textSmall,
                            theme.color
                                .grayscaleBackgroundWeak,
                        )
                        Column {
                            warnings.forEach { warning ->
                                Row(
                                    horizontalArrangement =
                                        Arrangement.spacedBy(
                                            theme.size.s8,
                                        ),
                                ) {
                                    DText(
                                        "•",
                                        theme.typography
                                            .textSmall,
                                        theme.color
                                            .warningDefaultStrong,
                                    )
                                    DText(
                                        warning,
                                        theme.typography
                                            .textSmall,
                                        theme.color
                                            .warningDefaultStrong,
                                    )
                                }
                            }
                        }
                        Column {
                            DText(
                                viewModel.l10n[
                                        L10NKey
                                            .scanSpeechProposalSourceTitle],
                                theme.typography.textXSmall,
                                theme.color
                                    .grayscaleBackgroundWeak,
                            )
                            DText(
                                proposal.sourceQuote,
                                theme.typography.textSmall,
                                theme.color
                                    .grayscaleBackgroundWeak,
                            )
                        }
                    }
                }
            }
        },
        accessibilityIdentifier =
            "scanSpeech.proposal.${proposal.id.name}.selected.$isSelected",
        isSelected = isSelected,
    )
}
