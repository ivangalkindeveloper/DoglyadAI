package com.medical.doglyad.ai.module.history

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.ErrorBodyView
import com.medical.doglyad.ai.ui.*

internal val LocalHistoryViewModel =
    staticCompositionLocalOf<HistoryViewModel> {
        error(
            "HistoryScreenView provides its model",
        )
    }

@Composable
fun HistoryScreenView(
    viewModel: HistoryViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    CompositionLocalProvider(
        LocalHistoryViewModel provides viewModel,
        LocalL10N provides viewModel.l10n,
        com.medical.doglyad.ai.core.LocalDependencyContainer provides
            viewModel.container,
    ) {
        DScreen(
            title = viewModel.l10n[L10NKey.historyTitle],
            onTapBack = viewModel::onTapBack,
            content = { toolbarInset, bottomHeight ->
                Box(
                    Modifier.fillMaxSize()
                        .padding(
                            top = toolbarInset,
                            bottom = bottomHeight,
                        )
                        .testTag(
                            "history.loadedCount.${viewModel.sections.sumOf { it.reports.size }}",
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (viewModel.sections.isNotEmpty()) HistoryListView()
                    else
                        when (state) {
                            is HistoryInitialState -> Unit
                            is HistoryEmptyState ->
                                Box(
                                    Modifier.fillMaxSize(),
                                    contentAlignment =
                                        Alignment.TopCenter,
                                ) {
                                    DScrollVStack(
                                        padding =
                                            PaddingValues(
                                                theme.size
                                                    .s16,
                                            ),
                                        content = {
                                            HistoryEmptyView()
                                        },
                                    )
                                }
                            is HistoryErrorState ->
                                Box(
                                    Modifier.padding(
                                        theme.size.s16,
                                    ),
                                ) {
                                    ErrorBodyView(
                                        viewModel.l10n[
                                                L10NKey
                                                    .errorUnknownDescription],
                                    )
                                }
                            is HistoryContentState -> Unit
                        }
                }
            },
            bottom = { HistoryBottomView() },
            accessibilityIdentifier = "history.screen",
        )
    }
}
