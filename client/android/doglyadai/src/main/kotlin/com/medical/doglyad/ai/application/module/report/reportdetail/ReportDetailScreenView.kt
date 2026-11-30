package com.medical.doglyad.ai.module.reportdetail

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.extension.*
import java.text.NumberFormat
import java.time.Instant

internal val LocalReportDetailViewModel =
    staticCompositionLocalOf<ReportDetailViewModel> {
        error(
            "ReportDetail owner is required",
        )
    }

@Composable
fun ReportDetailScreenView(
    viewModel: ReportDetailViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isProcessing =
        when (state) {
            is ReportDetailGenerationLoadingState -> true
            else -> false
        }
    val report = viewModel.report
    val examinationData = report.examinationData
    val theme = DTheme.current
    val l10n = viewModel.l10n
    val context = LocalContext.current
    val number =
        remember(
            l10n.locale,
        ) {
            NumberFormat.getNumberInstance(
                    l10n.locale,
                )
                .apply { isGroupingUsed = false }
        }
    CompositionLocalProvider(
        LocalReportDetailViewModel provides viewModel,
        LocalL10N provides l10n,
    ) {
        DScreen(
            title = l10n[L10NKey.reportTitle],
            subTitle = viewModel.subTitle,
            onTapBack = viewModel::onTapBack,
            trailing = {
                if (
                    report.actualModelReport.generation.status ==
                        com.medical.doglyad.ai.domain.UltrasoundReportGenerationStatus.completed
                )
                    DButton(
                        action = viewModel::onTapShare,
                        image =
                            com.medical.doglyad.ai.ui.R.drawable
                                .export,
                        isDisabled = isProcessing,
                        style = DButtonStyleType.circle,
                        accessibilityIdentifier =
                            "reportDetail.share",
                    )
            },
            content = { toolbarInset, bottomInset ->
                DScrollVStack(
                    spacing = 0.dp,
                    padding =
                        PaddingValues(
                            top =
                                toolbarInset +
                                    theme.size.s16,
                            bottom =
                                bottomInset + theme.size.s32,
                        ),
                    content = {
                        DText(
                            viewModel.container.ultrasoundExaminationTypesById[
                                    examinationData.ultrasoundExaminationTypeId]
                                ?.title
                                .orEmpty(),
                            font =
                                theme.typography.linkLarge,
                            modifier =
                                Modifier.padding(
                                        horizontal =
                                            theme.size.s16,
                                    )
                                    .padding(
                                        bottom =
                                            theme.size.s16,
                                    ),
                        )
                        ReportDetailPhotosView(
                            isProcessing,
                        )
                        Column(
                            Modifier.padding(
                                horizontal = theme.size.s16,
                            ),
                        ) {
                            DText(
                                l10n[
                                    L10NKey
                                        .scanExaminationDateLabel],
                                font =
                                    theme.typography
                                        .linkSmall,
                                color =
                                    theme.color
                                        .grayscalePlacehold,
                            )
                            DText(
                                Instant.parse(
                                        report.date,
                                    )
                                    .localizedDateTime(
                                        l10n.locale,
                                    ),
                                font =
                                    theme.typography
                                        .textSmall,
                                modifier =
                                    Modifier.padding(
                                        bottom =
                                            theme.size.s8,
                                    ),
                            )

                            DText(
                                l10n[
                                    L10NKey
                                        .scanExaminationNumberLabel],
                                font =
                                    theme.typography
                                        .linkSmall,
                                color =
                                    theme.color
                                        .grayscalePlacehold,
                            )
                            DText(
                                examinationData
                                    .examinationNumber,
                                font =
                                    theme.typography
                                        .textSmall,
                                modifier =
                                    Modifier.padding(
                                        bottom =
                                            theme.size.s8,
                                    ),
                            )

                            DText(
                                l10n[
                                    L10NKey
                                        .scanPatientNameLabel],
                                font =
                                    theme.typography
                                        .linkSmall,
                                color =
                                    theme.color
                                        .grayscalePlacehold,
                            )
                            DText(
                                examinationData.patientName,
                                font =
                                    theme.typography
                                        .textSmall,
                                modifier =
                                    Modifier.padding(
                                        bottom =
                                            theme.size.s8,
                                    ),
                            )

                            DText(
                                l10n[
                                    L10NKey
                                        .scanPatientGenderLabel],
                                font =
                                    theme.typography
                                        .linkSmall,
                                color =
                                    theme.color
                                        .grayscalePlacehold,
                            )
                            DText(
                                l10n.forGender(
                                    examinationData
                                        .patientGender,
                                ),
                                font =
                                    theme.typography
                                        .textSmall,
                                modifier =
                                    Modifier.padding(
                                        bottom =
                                            theme.size.s8,
                                    ),
                            )

                            DText(
                                l10n[
                                    L10NKey
                                        .scanPatientDateOfBirthLabel],
                                font =
                                    theme.typography
                                        .linkSmall,
                                color =
                                    theme.color
                                        .grayscalePlacehold,
                            )
                            DText(
                                Instant.parse(
                                        examinationData
                                            .patientDateOfBirth,
                                    )
                                    .localized(
                                        l10n.locale,
                                    ),
                                font =
                                    theme.typography
                                        .textSmall,
                                modifier =
                                    Modifier.padding(
                                        bottom =
                                            theme.size.s8,
                                    ),
                            )

                            examinationData.patientHeight?.let { patientHeight ->
                                DText(
                                    l10n[
                                        L10NKey
                                            .scanPatientHeightCMLabel],
                                    font =
                                        theme.typography
                                            .linkSmall,
                                    color =
                                        theme.color
                                            .grayscalePlacehold,
                                )
                                DText(
                                    number.format(
                                        patientHeight,
                                    ),
                                    font =
                                        theme.typography
                                            .textSmall,
                                    modifier =
                                        Modifier.padding(
                                            bottom =
                                                theme.size.s8,
                                        ),
                                )
                            }

                            examinationData.patientWeight?.let { patientWeight ->
                                DText(
                                    l10n[
                                        L10NKey
                                            .scanPatientWeightKGLabel],
                                    font =
                                        theme.typography
                                            .linkSmall,
                                    color =
                                        theme.color
                                            .grayscalePlacehold,
                                )
                                DText(
                                    number.format(
                                        patientWeight,
                                    ),
                                    font =
                                        theme.typography
                                            .textSmall,
                                    modifier =
                                        Modifier.padding(
                                            bottom =
                                                theme.size.s8,
                                        ),
                                )
                            }
                            DText(
                                l10n[
                                    L10NKey
                                        .scanExaminationDescriptionLabel],
                                font =
                                    theme.typography
                                        .linkSmall,
                                color =
                                    theme.color
                                        .grayscalePlacehold,
                            )
                            Box(
                                Modifier.padding(
                                    bottom = theme.size.s8,
                                ),
                            ) {
                                ReportDetailExpandableTextView(
                                    examinationData
                                        .examinationDescription,
                                    theme.color
                                        .grayscaleBackgroundWeak,
                                )
                            }
                            examinationData.patientComplaints
                                ?.takeIf { it.isNotEmpty() }
                                ?.let { complaints ->
                                    DText(
                                        l10n[
                                            L10NKey
                                                .scanPatientComplaintsLabel],
                                        font =
                                            theme.typography
                                                .linkSmall,
                                        color =
                                            theme.color
                                                .grayscalePlacehold,
                                    )
                                    Box(
                                        Modifier.padding(
                                            bottom =
                                                theme.size.s8,
                                        ),
                                    ) {
                                        ReportDetailExpandableTextView(
                                            complaints,
                                            theme.color
                                                .grayscaleBackgroundWeak,
                                        )
                                    }
                                }
                            DText(
                                l10n[
                                    L10NKey
                                        .reportActualModelResponseTitle],
                                font =
                                    theme.typography
                                        .linkLarge,
                                modifier =
                                    Modifier.padding(
                                            horizontal =
                                                theme.size.s8,
                                        )
                                        .padding(
                                            top =
                                                theme.size
                                                    .s16,
                                            bottom =
                                                theme.size
                                                    .s16,
                                        ),
                            )
                            Box(
                                Modifier.padding(
                                    bottom = theme.size.s8,
                                ),
                            ) {
                                ReportDetailModelReportCardView(
                                    report.actualModelReport,
                                    {
                                        viewModel.onTapCopy(
                                            report
                                                .actualModelReport,
                                            context,
                                        )
                                    },
                                    isProcessing,
                                )
                            }
                            Box(
                                Modifier.padding(
                                    bottom = theme.size.s16,
                                ),
                            ) {
                                NeuralModelCardView(
                                    viewModel
                                        .selectedNeuralModelTitle,
                                    viewModel
                                        .availableRequestCount,
                                    viewModel::
                                        onTapNeuralModelSelection,
                                    isProcessing,
                                )
                            }
                            SettingsAICardView(
                                viewModel.settingsAI,
                                viewModel::onTapSettingsAI,
                                isProcessing,
                            )
                            Box(
                                Modifier.padding(
                                    bottom = theme.size.s16,
                                ),
                            ) {
                                DButton(
                                    title =
                                        l10n[
                                            L10NKey
                                                .buttonRepeatGenerate],
                                    action =
                                        viewModel::
                                            onTapRepeatScan,
                                    image =
                                        com.medical.doglyad.ai.ui.R.drawable
                                            .refresh,
                                    isLoading = isProcessing,
                                    accessibilityIdentifier =
                                        "reportDetail.repeatScan",
                                )
                            }
                            if (report.previousModelReports.isNotEmpty()) {
                                DText(
                                    l10n[
                                        L10NKey
                                            .reportPreviousModelResponsesTitle],
                                    font =
                                        theme.typography
                                            .linkLarge,
                                    modifier =
                                        Modifier.padding(
                                                horizontal =
                                                    theme.size
                                                        .s8,
                                            )
                                            .padding(
                                                top =
                                                    theme.size
                                                        .s8,
                                                bottom =
                                                    theme.size
                                                        .s16,
                                            ),
                                )
                                report.previousModelReports.forEach { previous ->
                                    key(
                                        previous.id,
                                    ) {
                                        Box(
                                            Modifier.padding(
                                                bottom =
                                                    theme.size
                                                        .s8,
                                            ),
                                        ) {
                                            ReportDetailModelReportCardView(
                                                previous,
                                                {
                                                    viewModel
                                                        .onTapCopy(
                                                            previous,
                                                            context,
                                                        )
                                                },
                                                isProcessing,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    },
                )
            },
            accessibilityIdentifier = "reportDetail.screen",
        )
    }
}
