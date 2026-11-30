import DoglyadAIUI
import SwiftUI

struct ReportDetailScreenView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject private var container: DependencyContainer
    @EnvironmentObject var theme: DTheme
    @StateObject private var viewModel: ReportDetailViewModel

    init(
        viewModel: @autoclosure @escaping () -> ReportDetailViewModel,
    ) {
        _viewModel = StateObject(
            wrappedValue: viewModel(),
        )
    }

    private var report: UltrasoundExaminationReport {
        viewModel.report
    }

    private var examinationData: UltrasoundExaminationData {
        viewModel.report.examinationData
    }

    var body: some View {
        let isProcessing = switch viewModel.state {
        case _ as ReportDetailGenerationLoadingState: true
        default: false
        }

        DScreen(
            title: l10n[
                .reportTitle,
            ],
            subTitle: viewModel.subTitle,
            onTapBack: viewModel.onTapBack,
            trailing: {
                if report.actualModelReport.generation.status.isCompleted {
                    DButton(
                        image: .export,
                        action: viewModel.onTapShare,
                        isDisabled: isProcessing,
                        accessibilityIdentifier: "reportDetail.share",
                    )
                    .dStyle(
                        type: .circle,
                    )
                }
            },
        ) { toolbarInset, bottomInset in
            ScrollViewReader { _ in
                DScrollVStack(
                    spacing: .zero,
                    padding: EdgeInsets(
                        top: size.s16 + toolbarInset,
                        leading: .zero,
                        bottom: bottomInset + size.s32,
                        trailing: .zero,
                    ),
                ) {
                    DText(
                        text: LocalizedStringResource.forExaminationTypeById(
                            types: container.ultrasoundExaminationTypesById,
                            id: examinationData.ultrasoundExaminationTypeId,
                        ),
                    )
                    .dStyle(
                        font: typography.linkLarge,
                    )
                    .padding(
                        .horizontal,
                        size.s16,
                    )
                    .padding(
                        .bottom,
                        size.s16,
                    )

                    ReportDetailPhotosView(
                        isDisabled:
                        isProcessing,
                    )

                    VStack(
                        alignment: .leading,
                        spacing: .zero,
                    ) {
                        DText(
                            text: l10n[
                                .scanExaminationDateLabel,
                            ],
                        )
                        .dStyle(
                            font: typography.linkSmall,
                            color: color.grayscalePlacehold,
                        )

                        DText(
                            text: report.date.localizedDateTime(
                                locale: l10n.locale,
                            ),
                        )
                        .dStyle(
                            font: typography.textSmall,
                        )
                        .padding(
                            .bottom,
                            size.s8,
                        )

                        DText(
                            text: l10n[
                                .scanExaminationNumberLabel,
                            ],
                        )
                        .dStyle(
                            font: typography.linkSmall,
                            color: color.grayscalePlacehold,
                        )

                        DText(
                            text: examinationData.examinationNumber,
                        )
                        .dStyle(
                            font: typography.textSmall,
                        )
                        .padding(
                            .bottom,
                            size.s8,
                        )

                        DText(
                            text: l10n[
                                .scanPatientNameLabel,
                            ],
                        )
                        .dStyle(
                            font: typography.linkSmall,
                            color: color.grayscalePlacehold,
                        )

                        DText(
                            text: examinationData.patientName,
                        )
                        .dStyle(
                            font: typography.textSmall,
                        )
                        .padding(
                            .bottom,
                            size.s8,
                        )

                        DText(
                            text: l10n[
                                .scanPatientGenderLabel,
                            ],
                        )
                        .dStyle(
                            font: typography.linkSmall,
                            color: color.grayscalePlacehold,
                        )

                        DText(
                            text: l10n.forGender(
                                gender: examinationData.patientGender,
                            ),
                        )
                        .dStyle(
                            font: typography.textSmall,
                        )
                        .padding(
                            .bottom,
                            size.s8,
                        )

                        DText(
                            text: l10n[
                                .scanPatientDateOfBirthLabel,
                            ],
                        )
                        .dStyle(
                            font: typography.linkSmall,
                            color: color.grayscalePlacehold,
                        )

                        DText(
                            text: examinationData.patientDateOfBirth.localized(
                                locale: l10n.locale,
                            ),
                        )
                        .dStyle(
                            font: typography.textSmall,
                        )
                        .padding(
                            .bottom,
                            size.s8,
                        )

                        if let patientHeight = examinationData.patientHeight {
                            DText(
                                text: l10n[
                                    .scanPatientHeightCMLabel,
                                ],
                            )
                            .dStyle(
                                font: typography.linkSmall,
                                color: color.grayscalePlacehold,
                            )

                            DText(
                                text: patientHeight.formatted(
                                    .number.grouping(
                                        .never,
                                    ),
                                ),
                            )
                            .dStyle(
                                font: typography.textSmall,
                            )
                            .padding(
                                .bottom,
                                size.s8,
                            )
                        }

                        if let patientWeight = examinationData.patientWeight {
                            DText(
                                text: l10n[
                                    .scanPatientWeightKGLabel,
                                ],
                            )
                            .dStyle(
                                font: typography.linkSmall,
                                color: color.grayscalePlacehold,
                            )

                            DText(
                                text: patientWeight.formatted(
                                    .number.grouping(
                                        .never,
                                    ),
                                ),
                            )
                            .dStyle(
                                font: typography.textSmall,
                            )
                            .padding(
                                .bottom,
                                size.s8,
                            )
                        }

                        DText(
                            text: l10n[
                                .scanExaminationDescriptionLabel,
                            ],
                        )
                        .dStyle(
                            font: typography.linkSmall,
                            color: color.grayscalePlacehold,
                        )

                        ReportDetailExpandableTextView(
                            text: examinationData.examinationDescription,
                            backgroundColor: color.grayscaleBackgroundWeak,
                        )
                        .padding(
                            .bottom,
                            size.s8,
                        )

                        if let patientComplaints = examinationData.patientComplaints,
                           !patientComplaints.isEmpty
                        {
                            DText(
                                text: l10n[
                                    .scanPatientComplaintsLabel,
                                ],
                            )
                            .dStyle(
                                font: typography.linkSmall,
                                color: color.grayscalePlacehold,
                            )

                            ReportDetailExpandableTextView(
                                text: patientComplaints,
                                backgroundColor: color.grayscaleBackgroundWeak,
                            )
                            .padding(
                                .bottom,
                                size.s8,
                            )
                            .transition(
                                .opacity,
                            )
                        }

                        DText(
                            text: l10n[
                                .reportActualModelResponseTitle,
                            ],
                        )
                        .dStyle(
                            font: typography.linkLarge,
                        )
                        .padding(
                            .top,
                            size.s16,
                        )
                        .padding(
                            .horizontal,
                            size.s8,
                        )
                        .padding(
                            .bottom,
                            size.s16,
                        )

                        ReportDetailModelReportCardView(
                            report: report.actualModelReport,
                            onTapCopy: {
                                viewModel.onTapCopy(
                                    report: report.actualModelReport,
                                )
                            },
                            isDisabled:
                            isProcessing,
                        )
                        .padding(
                            .top,
                            toolbarInset,
                        )
                        .id(
                            ReportDetailViewModel.actualModelReportCardScrollId(
                                toolbarInset: toolbarInset,
                            ),
                        )
                        .padding(
                            .top,
                            -toolbarInset,
                        )
                        .padding(
                            .bottom,
                            size.s8,
                        )

                        NeuralModelCardView(
                            modelTitle: viewModel.selectedNeuralModelTitle,
                            availableRequestCount: viewModel.availableRequestCount,
                            onTap: viewModel.onTapNeuralModelSelection,
                            isDisabled:
                            isProcessing,
                        )
                        .padding(
                            .bottom,
                            size.s16,
                        )

                        SettingsAICardView(
                            settings: viewModel.settingsAI,
                            onTap: viewModel.onTapSettingsAI,
                            isDisabled:
                            isProcessing,
                        )

                        DButton(
                            image: .refresh,
                            title: l10n[
                                .buttonRepeatGenerate,
                            ],
                            action: {
                                viewModel.onTapRepeatScan()
                            },
                            isLoading: isProcessing,
                        )
                        .dStyle(
                            type: .primaryButton,
                        )
                        .padding(
                            .bottom,
                            size.s16,
                        )

                        if !report.previousModelReports.isEmpty {
                            Group {
                                DText(
                                    text: l10n[
                                        .reportPreviousModelResponsesTitle,
                                    ],
                                )
                                .dStyle(
                                    font: typography.linkLarge,
                                )
                                .padding(
                                    .top,
                                    size.s8,
                                )
                                .padding(
                                    .horizontal,
                                    size.s8,
                                )
                                .padding(
                                    .bottom,
                                    size.s16,
                                )

                                ForEach(
                                    report.previousModelReports,
                                ) { modelReport in
                                    ReportDetailModelReportCardView(
                                        report: modelReport,
                                        onTapCopy: {
                                            viewModel.onTapCopy(
                                                report: modelReport,
                                            )
                                        },
                                        isDisabled:
                                        isProcessing,
                                    )
                                    .padding(
                                        .bottom,
                                        size.s8,
                                    )
                                }
                            }
                            .transition(
                                .opacity,
                            )
                        }
                    }
                    .padding(
                        .horizontal,
                        size.s16,
                    )
                }
            }
        }
        .onAppear(
            perform: viewModel.onAppear,
        )
        .environmentObject(
            viewModel,
        )
        .onDisappear(
            perform: viewModel.onDisappear,
        )
    }
}
