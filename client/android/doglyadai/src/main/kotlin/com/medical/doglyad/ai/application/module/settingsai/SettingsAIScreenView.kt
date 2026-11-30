package com.medical.doglyad.ai.module.settingsai

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.input.*
import com.medical.doglyad.ai.R
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.SectionHeaderView
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.modifier.PaidBadgeModifier

internal val LocalSettingsAIViewModel =
    staticCompositionLocalOf<SettingsAIViewModel> {
        error(
            "SettingsAIScreenView provides its model",
        )
    }

@OptIn(
    ExperimentalFoundationApi::class,
)
@Composable
fun SettingsAIScreenView(
    viewModel: SettingsAIViewModel,
) {
    val theme = DTheme.current
    val l10n = viewModel.l10n
    val focus = remember {
        mutableStateOf<SettingsAIFocus?>(
            null,
        )
    }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    LaunchedEffect(
        viewModel.focus,
    ) {
        focus.value = viewModel.focus
        if (viewModel.focus == null) focusManager.clearFocus()
    }
    LaunchedEffect(
        focus.value,
    ) {
        viewModel.onFocusChanged(
            focus.value,
        )
    }
    CompositionLocalProvider(
        LocalSettingsAIViewModel provides viewModel,
        LocalL10N provides l10n,
    ) {
        DScreen(
            title = l10n[L10NKey.settingsAITitle],
            onTapBack = viewModel::onTapBack,
            onTapBody = viewModel::unfocus,
            content = { toolbarInset, bottomInset ->
                DFocusScrollView(
                    focus.value,
                    modifier =
                        Modifier.padding(
                            top = toolbarInset,
                        ),
                    focusIndexes =
                        mapOf(
                            SettingsAIFocus.temperature to 8,
                            SettingsAIFocus.length to 10,
                        ),
                    padding =
                        PaddingValues(
                            start = theme.size.s16,
                            end = theme.size.s16,
                            top = theme.size.s16,
                            bottom =
                                bottomInset + theme.size.s16,
                        ),
                    lazyContent = {
                        stickyHeader {
                            SectionHeaderView(
                                l10n[
                                    L10NKey
                                        .settingsAISpeechTitle],
                            )
                        }
                        item {
                            Column(
                                Modifier.padding(
                                    bottom = theme.size.s4,
                                ),
                            ) {
                                DListButtonCard(
                                    title =
                                        l10n[
                                            L10NKey
                                                .settingsAITranscriberTitle],
                                    description =
                                        l10n[
                                            viewModel.transcriberType
                                                .titleKey],
                                    action =
                                        viewModel::
                                            onTapTranscriber,
                                    accessibilityIdentifier =
                                        "settingsAI.transcriber",
                                )
                            }
                        }
                        item {
                            DListButtonCard(
                                title =
                                    l10n[
                                        L10NKey
                                            .settingsAITranscriptParserTitle],
                                description =
                                    l10n[
                                        viewModel.effectiveTranscriptParserType
                                            .titleKey],
                                action =
                                    viewModel::
                                        onTapTranscriptParser,
                                isDisabled =
                                    !viewModel
                                        .isTranscriptParserSelectionEnabled,
                                accessibilityIdentifier =
                                    "settingsAI.transcriptParser",
                            )
                        }
                        item {
                            Spacer(
                                Modifier.height(
                                    theme.size.s16,
                                ),
                            )
                        }
                        stickyHeader {
                            SectionHeaderView(
                                l10n[
                                    L10NKey
                                        .settingsAIReportGenerationTitle],
                            )
                        }
                        item {
                            Column(
                                Modifier.padding(
                                    bottom = theme.size.s4,
                                ),
                            ) {
                                DListButtonCard(
                                    title =
                                        l10n[
                                            L10NKey
                                                .settingsAINeuralModelTitle],
                                    description =
                                        viewModel.neuralModel
                                            .title,
                                    action =
                                        viewModel::
                                            onTapNeuralModelSelection,
                                    image =
                                        R.drawable.icon_ai,
                                    accessibilityIdentifier =
                                        "settingsAI.neuralModel",
                                )
                            }
                        }
                        item {
                            Column(
                                Modifier.padding(
                                    bottom = theme.size.s4,
                                ),
                            ) {
                                PaidBadgeModifier(
                                    viewModel
                                        .reportGenerationSettingsAvailability,
                                ) {
                                    DCard(
                                        viewModel::
                                            toggleIsMarkdown,
                                        content = {
                                            Row(
                                                Modifier
                                                    .fillMaxWidth(),
                                                verticalAlignment =
                                                    Alignment
                                                        .CenterVertically,
                                            ) {
                                                DText(
                                                    l10n[
                                                        L10NKey
                                                            .settingsAIMarkdownLabel],
                                                    theme.typography
                                                        .linkSmall,
                                                    modifier =
                                                        Modifier
                                                            .weight(
                                                                1f,
                                                            ),
                                                )
                                                Spacer(
                                                    Modifier
                                                        .width(
                                                            theme.size
                                                                .s16,
                                                        ),
                                                )
                                                DToggle(
                                                    title =
                                                        "",
                                                    value =
                                                        viewModel
                                                            .isMarkdown,
                                                    onCheckedChanged =
                                                        null,
                                                    isDisabled =
                                                        !viewModel
                                                            .isReportGenerationSettingsEnabled,
                                                )
                                            }
                                        },
                                        isDisabled =
                                            !viewModel
                                                .isReportGenerationSettingsEnabled,
                                        accessibilityElement =
                                            DAccessibilityChildBehavior
                                                .combine,
                                        accessibilityIdentifier =
                                            "settingsAI.markdown",
                                        isSelected =
                                            viewModel
                                                .isMarkdown,
                                    )
                                }
                            }
                        }
                        item {
                            DText(
                                l10n[
                                    L10NKey
                                        .settingsAIMarkdownDescription],
                                theme.typography.textXSmall,
                                theme.color
                                    .grayscalePlacehold,
                                modifier =
                                    Modifier.padding(
                                            horizontal =
                                                theme.size.s8,
                                        )
                                        .padding(
                                            bottom =
                                                theme.size.s8,
                                        ),
                            )
                        }
                        item {
                            Column(
                                Modifier.padding(
                                    bottom = theme.size.s4,
                                ),
                            ) {
                                PaidBadgeModifier(
                                    viewModel
                                        .reportGenerationSettingsAvailability,
                                ) {
                                    DTextField(
                                        controller =
                                            viewModel
                                                .temperatureTextController,
                                        title =
                                            l10n[
                                                L10NKey
                                                    .settingsAITemperatureLabel],
                                        placeholder =
                                            l10n[
                                                L10NKey
                                                    .settingsAITemperaturePlaceholder],
                                        focus =
                                            DTextFieldFocus(
                                                SettingsAIFocus
                                                    .temperature,
                                                focus,
                                            ),
                                        mode =
                                            DTextFieldSingleLineMode(
                                                ImeAction
                                                    .Next,
                                            ),
                                        keyboardType =
                                            KeyboardType
                                                .Decimal,
                                        onSubmit =
                                            viewModel::
                                                onSubmit,
                                        isDisabled =
                                            !viewModel
                                                .isReportGenerationSettingsEnabled,
                                        accessibilityIdentifier =
                                            "settingsAI.temperature",
                                    )
                                }
                            }
                        }
                        item {
                            DText(
                                l10n[
                                    L10NKey
                                        .settingsAITemperatureDescription],
                                theme.typography.textXSmall,
                                theme.color
                                    .grayscalePlacehold,
                                modifier =
                                    Modifier.padding(
                                            horizontal =
                                                theme.size.s8,
                                        )
                                        .padding(
                                            bottom =
                                                theme.size.s8,
                                        ),
                            )
                        }
                        item {
                            Column(
                                Modifier.padding(
                                    bottom = theme.size.s4,
                                ),
                            ) {
                                PaidBadgeModifier(
                                    viewModel
                                        .reportGenerationSettingsAvailability,
                                ) {
                                    DTextField(
                                        controller =
                                            viewModel
                                                .maxTokensTextController,
                                        title =
                                            l10n[
                                                L10NKey
                                                    .settingsAIMaxTokensLabel],
                                        placeholder =
                                            l10n[
                                                L10NKey
                                                    .settingsAIMaxTokensPlaceholder],
                                        focus =
                                            DTextFieldFocus(
                                                SettingsAIFocus
                                                    .length,
                                                focus,
                                            ),
                                        mode =
                                            DTextFieldSingleLineMode(
                                                ImeAction
                                                    .Done,
                                            ),
                                        keyboardType =
                                            KeyboardType
                                                .Number,
                                        onSubmit =
                                            viewModel::
                                                onSubmit,
                                        isDisabled =
                                            !viewModel
                                                .isReportGenerationSettingsEnabled,
                                        accessibilityIdentifier =
                                            "settingsAI.maxTokens",
                                    )
                                }
                            }
                        }
                        item {
                            DText(
                                l10n[
                                    L10NKey
                                        .settingsAIMaxTokensDescription],
                                theme.typography.textXSmall,
                                theme.color
                                    .grayscalePlacehold,
                                modifier =
                                    Modifier.padding(
                                        horizontal =
                                            theme.size.s8,
                                    ),
                            )
                        }
                    },
                    accessibilityIdentifier =
                        "settingsAI.list",
                )
            },
            bottom = {
                Column(
                    Modifier.padding(
                        theme.size.s16,
                    ),
                ) {
                    DButton(
                        title = l10n[L10NKey.buttonSave],
                        action = viewModel::onTapSave,
                        accessibilityIdentifier =
                            "settingsAI.save",
                    )
                }
            },
            keyboardToolbar = {
                if (focus.value != null)
                    DToolbar(
                        onTapUp =
                            if (viewModel.isPreviousFieldFocusable) viewModel::onTapToolbarUp
                            else null,
                        onTapDown =
                            if (viewModel.isNextFieldFocusable) viewModel::onTapToolbarDown
                            else null,
                        onTapDone = viewModel::unfocus,
                        trailButtons =
                            listOf(
                                {
                                DToolbarButton(
                                    DToolbarButton.Style
                                        .primaryDefault,
                                    content =
                                        DToolbarButton.Content
                                            .Text(
                                                l10n[
                                                    L10NKey
                                                        .buttonSave],
                                            ),
                                    action =
                                        viewModel::onTapSave,
                                )
                            },
                                ),
                    )
            },
        )
    }
}
