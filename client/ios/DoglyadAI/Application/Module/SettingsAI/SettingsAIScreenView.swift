import DoglyadAIUI
import SwiftUI

struct SettingsAIScreenView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    @StateObject private var viewModel: SettingsAIViewModel
    @FocusState private var focus: SettingsAIFocus?

    init(
        viewModel: @autoclosure @escaping () -> SettingsAIViewModel,
    ) {
        _viewModel = StateObject(
            wrappedValue: viewModel(),
        )
    }

    var body: some View {
        DScreen(
            title: l10n[
                .settingsAITitle,
            ],
            onTapBack: viewModel.onTapBack,
            onTapBody: viewModel.unfocus,
            content: { toolbarInset, bottomInset in
                DFocusScrollView(
                    focus: focus,
                ) {
                    LazyVStack(
                        alignment: .leading,
                        spacing: .zero,
                        pinnedViews: [.sectionHeaders],
                    ) {
                        Section {
                            DListButtonCard(
                                title: l10n[
                                    .settingsAITranscriberTitle,
                                ],
                                description: l10n[
                                    viewModel.transcriberType.titleKey,
                                ],
                                action: viewModel.onTapTranscriber,
                            )
                            .padding(
                                .bottom,
                                size.s4,
                            )

                            DListButtonCard(
                                title: l10n[
                                    .settingsAITranscriptParserTitle,
                                ],
                                description: l10n[
                                    viewModel.effectiveTranscriptParserType.titleKey,
                                ],
                                action: viewModel.onTapTranscriptParser,
                                isDisabled: !viewModel.isTranscriptParserSelectionEnabled,
                            )
                        } header: {
                            SectionHeaderView(
                                title: l10n[
                                    .settingsAISpeechTitle,
                                ],
                            )
                        } footer: {
                            Color.clear
                                .frame(
                                    height: size.s16,
                                )
                        }

                        Section {
                            DListButtonCard(
                                image: .iconAI,
                                title: l10n[
                                    .settingsAINeuralModelTitle,
                                ],
                                description: LocalizedStringResource(
                                    stringLiteral: viewModel.neuralModel.title,
                                ),
                                action: viewModel.onTapNeuralModelSelection,
                            )
                            .contentTransition(
                                .opacity,
                            )
                            .padding(
                                .bottom,
                                size.s4,
                            )

                            DCard(
                                action: {
                                    viewModel.toggleIsMarkdown()
                                },
                                content: {
                                    HStack(
                                        alignment: .center,
                                    ) {
                                        DText(
                                            text: l10n[
                                                .settingsAIMarkdownLabel,
                                            ],
                                        )
                                        .dStyle(
                                            font: typography.linkSmall,
                                        )

                                        Spacer(
                                            minLength: size.s16,
                                        )

                                        DToggle(
                                            title: "",
                                            value: .constant(
                                                viewModel.isMarkdown,
                                            ),
                                            isDisabled:
                                            !viewModel.isReportGenerationSettingsEnabled,
                                        )
                                        .labelsHidden()
                                        .toggleStyle(
                                            .switch,
                                        )
                                        .allowsHitTesting(
                                            false,
                                        )
                                    }
                                    .frame(
                                        maxWidth: .infinity,
                                        alignment: .leading,
                                    )
                                    .foregroundStyle(
                                        color.grayscaleHeader,
                                    )
                                },
                                isDisabled:
                                !viewModel.isReportGenerationSettingsEnabled,
                                accessibilityElement: .combine,
                                accessibilityIdentifier: "settingsAI.markdown",
                                accessibilityTraits: viewModel.isMarkdown ? .isSelected : [],
                            )
                            .paidBadge(
                                availability: viewModel.reportGenerationSettingsAvailability,
                            )
                            .padding(
                                .bottom,
                                size.s4,
                            )

                            DText(
                                text: l10n[
                                    .settingsAIMarkdownDescription,
                                ],
                            )
                            .dStyle(
                                font: typography.textXSmall,
                                color: color.grayscalePlacehold,
                            )
                            .padding(
                                .horizontal,
                                size.s8,
                            )
                            .padding(
                                .bottom,
                                size.s8,
                            )

                            DTextField(
                                controller: viewModel.temperatureTextController,
                                focus: DTextFieldFocus(
                                    value: .temperature,
                                    state: $focus,
                                ),
                                title: l10n[
                                    .settingsAITemperatureLabel,
                                ],
                                placeholder: l10n[
                                    .settingsAITemperaturePlaceholder,
                                ],
                                mode: DTextFieldSingleLineMode(
                                    submitLabel: .next,
                                ),
                                keyboardType: .decimalPad,
                                isDisabled:
                                !viewModel.isReportGenerationSettingsEnabled,
                                accessibilityIdentifier: "settingsAI.temperature",
                            )
                            .paidBadge(
                                availability: viewModel.reportGenerationSettingsAvailability,
                            )

                            .id(
                                SettingsAIFocus.temperature,
                            )
                            .padding(
                                .bottom,
                                size.s4,
                            )

                            DText(
                                text: l10n[
                                    .settingsAITemperatureDescription,
                                ],
                            )
                            .dStyle(
                                font: typography.textXSmall,
                                color: color.grayscalePlacehold,
                            )
                            .padding(
                                .horizontal,
                                size.s8,
                            )
                            .padding(
                                .bottom,
                                size.s8,
                            )

                            DTextField(
                                controller: viewModel.maxTokensTextController,
                                focus: DTextFieldFocus(
                                    value: .length,
                                    state: $focus,
                                ),
                                title: l10n[
                                    .settingsAIMaxTokensLabel,
                                ],
                                placeholder: l10n[
                                    .settingsAIMaxTokensPlaceholder,
                                ],
                                mode: DTextFieldSingleLineMode(
                                    submitLabel: .done,
                                ),
                                keyboardType: .numberPad,
                                isDisabled:
                                !viewModel.isReportGenerationSettingsEnabled,
                                accessibilityIdentifier: "settingsAI.maxTokens",
                            )
                            .paidBadge(
                                availability: viewModel.reportGenerationSettingsAvailability,
                            )

                            .id(
                                SettingsAIFocus.length,
                            )
                            .padding(
                                .bottom,
                                size.s4,
                            )

                            DText(
                                text: l10n[
                                    .settingsAIMaxTokensDescription,
                                ],
                            )
                            .dStyle(
                                font: typography.textXSmall,
                                color: color.grayscalePlacehold,
                            )
                            .padding(
                                .horizontal,
                                size.s8,
                            )
                        } header: {
                            SectionHeaderView(
                                title: l10n[
                                    .settingsAIReportGenerationTitle,
                                ],
                            )
                        }
                    }
                    .padding(
                        size.s16,
                    )
                }
                .contentMargins(
                    .top,
                    toolbarInset,
                    for: .scrollContent,
                )
                .contentMargins(
                    .bottom,
                    bottomInset,
                    for: .scrollContent,
                )
            },
            bottom: {
                DButton(
                    title: l10n[
                        .buttonSave,
                    ],
                    action: viewModel.onTapSave,
                )
                .dStyle(
                    type: .primaryButton,
                )
                .padding(
                    size.s16,
                )
            },
            keyboardToolbar: {
                if focus != nil {
                    DToolbar(
                        onTapUp: viewModel.isPreviousFieldFocusable ? {
                            viewModel.onTapToolbarUp()
                        } : nil,
                        onTapDown: viewModel.isNextFieldFocusable ? {
                            viewModel.onTapToolbarDown()
                        } : nil,
                        onTapDone: viewModel.unfocus,
                        trailButtons: [
                            DToolbarButton(
                                style: .primaryDefault,
                                content: .text(
                                    l10n[
                                        .buttonSave,
                                    ],
                                ),
                                action: viewModel.onTapSave,
                            ),
                        ],
                    )
                }
            },
        )
        .environmentObject(
            viewModel,
        )
        .onAppear(
            perform: viewModel.onAppear,
        )
        .onSubmit {
            viewModel.onSubmit()
        }
        .onChange(
            of: focus,
            initial: true,
        ) { _, newValue in
            guard viewModel.focus != newValue else {
                return
            }
            viewModel.onFocusChanged(
                newFocus: newValue,
            )
        }
        .onChange(
            of: viewModel.focus,
            initial: true,
        ) { _, newValue in
            guard focus != newValue else {
                return
            }
            focus = newValue
        }
        .scrollDismissesKeyboard(
            .interactively,
        )
        .onDisappear(
            perform: viewModel.onDisappear,
        )
    }
}
