package com.medical.doglyad.ai.module.selectneuralmodel

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*

internal val LocalSelectNeuralModelViewModel =
    staticCompositionLocalOf<SelectNeuralModelViewModel> {
        error(
            "SelectNeuralModelBottomSheetView provides its model",
        )
    }

@Composable
fun SelectNeuralModelBottomSheetView(
    viewModel: SelectNeuralModelViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    val l10n = viewModel.l10n
    CompositionLocalProvider(
        LocalSelectNeuralModelViewModel provides viewModel,
        LocalL10N provides l10n,
    ) {
        DBottomSheet(
            title = l10n[L10NKey.selectNeuralModelTitle],
            onDismiss = viewModel::onTapBack,
            fraction = .8,
            content = { toolbarInset, bottomInset ->
                DScrollVStack(
                    alignment = Alignment.CenterHorizontally,
                    spacing = theme.size.s8,
                    padding =
                        PaddingValues(
                            top =
                                toolbarInset +
                                    theme.size.s16,
                            bottom =
                                bottomInset + theme.size.s16,
                            start = theme.size.s16,
                            end = theme.size.s16,
                        ),
                    content = {
                        viewModel.models.forEach { item ->
                            DBadge(
                                listOf(
                                    DBadgeData(
                                        l10n[
                                            L10NKey
                                                .subscriptionProLabel],
                                        viewModel
                                            .isProBadgeVisible(
                                                item,
                                            ),
                                        true,
                                    ),
                                    DBadgeData(
                                        l10n[
                                            L10NKey
                                                .neuralModelComingSoonLabel],
                                        viewModel
                                            .isComingSoonBadgeVisible(
                                                item,
                                            ),
                                    ),
                                ),
                                content = {
                                    DListButtonCard(
                                        title = item.title,
                                        description =
                                            l10n.text(
                                                L10NKey
                                                    .neuralModelDetailsDescription,
                                                mapOf(
                                                    L10NParameter.id to
                                                        item
                                                            .id,
                                                    L10NParameter.format to
                                                        item
                                                            .format,
                                                    L10NParameter.contextLabel to
                                                        l10n[
                                                            L10NKey
                                                                .neuralModelContextLengthDescription],
                                                    L10NParameter.contextLength to
                                                        item.contextLength
                                                            .toString(),
                                                    L10NParameter.description to
                                                        item
                                                            .description,
                                                ),
                                            ),
                                        action = {
                                            viewModel
                                                .onModelTap(
                                                    item,
                                                )
                                        },
                                        isSelected =
                                            state.currentValue ==
                                                item,
                                        isDisabled =
                                            !viewModel
                                                .isSelectionEnabled(
                                                    item,
                                                ),
                                        accessibilityIdentifier =
                                            "neuralModel.${item.id}",
                                    )
                                },
                            )
                        }
                    },
                )
            },
            bottom = {
                DText(
                    l10n[
                        L10NKey
                            .neuralModelAddingDescription],
                    theme.typography.textSmall,
                    theme.color.grayscalePlacehold,
                    alignment = TextAlign.Center,
                    modifier =
                        Modifier.fillMaxWidth()
                            .padding(
                                top = theme.size.s16,
                                start = theme.size.s16,
                                end = theme.size.s16,
                            ),
                )
            },
        )
    }
}
