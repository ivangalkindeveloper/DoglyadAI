package com.medical.doglyad.ai.module.reportdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.extension.localized
import java.time.Instant

@Composable
fun ReportDetailModelReportCardView(
    report: UltrasoundExaminationModelReport,
    onTapCopy: () -> Unit,
    isDisabled: Boolean = false,
) {
    val viewModel = LocalReportDetailViewModel.current
    val theme = DTheme.current
    val l10n = viewModel.l10n
    val generationFailureTitle =
        when (report.generation.status) {
            UltrasoundReportGenerationStatus.generating,
            UltrasoundReportGenerationStatus.completed -> null
            UltrasoundReportGenerationStatus.interrupted -> L10NKey.reportGenerationInterruptedLabel
            UltrasoundReportGenerationStatus.failed,
            UltrasoundReportGenerationStatus.cancelled -> L10NKey.reportGenerationIncompleteLabel
        }
    Column(
        Modifier.fillMaxWidth()
            .background(
                theme.color.grayscaleBackground,
                RoundedCornerShape(
                    theme.size.cardCornerRadius,
                ),
            )
            .padding(
                theme.size.s16,
            ),
    ) {
        Row(
            Modifier.padding(
                bottom = theme.size.s16,
            ),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                Modifier.weight(
                    1f,
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                ) {
                    DText(
                        l10n[
                            L10NKey
                                .reportResponseModelLabel],
                        font = theme.typography.textSmall,
                        modifier =
                            Modifier.padding(
                                end = theme.size.s4,
                            ),
                    )
                    viewModel.container.ultrasoundExaminationNeuralModels
                        .firstOrNull { it.id == report.modelId }
                        ?.let { neuralModel ->
                            DText(
                                neuralModel.title,
                                font =
                                    theme.typography
                                        .linkSmall,
                            )
                        }
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                ) {
                    DText(
                        l10n[
                            L10NKey.reportResponseDateLabel],
                        font = theme.typography.textSmall,
                        modifier =
                            Modifier.padding(
                                end = theme.size.s4,
                            ),
                    )
                    DText(
                        Instant.parse(
                                report.date,
                            )
                            .localized(
                                l10n.locale,
                            ),
                        font = theme.typography.linkSmall,
                    )
                }
            }
            if (report.generation.status == UltrasoundReportGenerationStatus.completed)
                Box(
                    Modifier.padding(
                        start = theme.size.s8,
                    ),
                ) {
                    DTextButton(
                        onTapCopy,
                        content = {
                            DIcon(
                                com.medical.doglyad.ai.ui.R.drawable
                                    .copy,
                                color =
                                    theme.color
                                        .primaryDefault,
                                height = theme.size.s20,
                            )
                        },
                        isDisabled = isDisabled,
                        accessibilityIdentifier =
                            "reportDetail.copy.${report.modelId}",
                    )
                }
        }
        if (generationFailureTitle != null)
            Box(
                Modifier.padding(
                    bottom = theme.size.s16,
                ),
            ) {
                DMessageCard(
                    DMessageType.error,
                    l10n[generationFailureTitle],
                    alignment = TextAlign.Center,
                )
            }
        Column(
            Modifier.dShimmer(
                report.generation.status ==
                    UltrasoundReportGenerationStatus
                        .generating,
                cornerRadius = 0.dp,
                isContentMasked = true,
            ),
        ) {
            ReportDetailModelReportSectionView(
                l10n[L10NKey.reportDescriptionTitle],
                report.description,
                12,
                isDisabled,
            )
            Box(
                Modifier.padding(
                    top = theme.size.s16,
                ),
            ) {
                ReportDetailModelReportSectionView(
                    l10n[L10NKey.reportConclusionTitle],
                    report.conclusion,
                    8,
                    isDisabled,
                )
            }
            report.recommendations?.let { text ->
                Box(
                    Modifier.padding(
                        top = theme.size.s16,
                    ),
                ) {
                    ReportDetailModelReportSectionView(
                        l10n[
                            L10NKey
                                .reportRecommendationsTitle],
                        text,
                        8,
                        isDisabled,
                    )
                }
            }
            report.descriptionRemarks?.let { text ->
                Box(
                    Modifier.padding(
                        top = theme.size.s16,
                    ),
                ) {
                    ReportDetailModelReportSectionView(
                        l10n[
                            L10NKey
                                .reportDescriptionRemarksTitle],
                        text,
                        8,
                        isDisabled,
                    )
                }
            }
        }
    }
}
