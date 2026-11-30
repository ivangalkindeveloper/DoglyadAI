package com.medical.doglyad.ai.module.history

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.application.view.SectionHeaderView
import com.medical.doglyad.ai.ui.*
import kotlinx.coroutines.flow.first

internal val LocalHistoryListState =
    staticCompositionLocalOf<LazyListState> {
        error(
            "HistoryListView provides its scroll state",
        )
    }

@OptIn(
    ExperimentalFoundationApi::class,
)
@Composable
fun HistoryListView() {
    val viewModel = LocalHistoryViewModel.current
    val theme = DTheme.current
    val listState = rememberLazyListState()
    val isPreviewScrollEnd = LocalDPreviewScrollEnd.current
    val count = viewModel.sections.sumOf { it.reports.size + 2 } + 1
    LaunchedEffect(
        isPreviewScrollEnd,
        count,
    ) {
        if (isPreviewScrollEnd) {
            snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it == count }
            listState.scrollToItem(
                count - 1,
            )
        }
    }
    CompositionLocalProvider(
        LocalHistoryListState provides listState,
    ) {
        DMaterialScope {
            LazyColumn(
                Modifier.fillMaxSize()
                    .testTag(
                        "history.list",
                    ),
                state = listState,
                contentPadding =
                    PaddingValues(
                        theme.size.s16,
                    ),
                verticalArrangement =
                    Arrangement.spacedBy(
                        0.dp,
                    ),
            ) {
                viewModel.sections.forEach { section ->
                    stickyHeader(
                        key = "day.${section.id}",
                    ) {
                        SectionHeaderView(
                            section.title,
                        )
                    }
                    items(
                        section.reports,
                        key = { it.id },
                    ) { report ->
                        DMaterialSource(
                            Modifier.padding(
                                bottom = theme.size.s4,
                            ),
                        ) {
                            HistoryCardView(
                                report,
                            ) {
                                viewModel.onTapReport(
                                    report,
                                )
                            }
                        }
                    }
                    item(
                        key = "footer.${section.id}",
                    ) {
                        Spacer(
                            Modifier.height(
                                theme.size.s12,
                            ),
                        )
                    }
                }
                item(
                    key = "pagination",
                ) {
                    HistoryPaginationView()
                }
            }
        }
    }
}
