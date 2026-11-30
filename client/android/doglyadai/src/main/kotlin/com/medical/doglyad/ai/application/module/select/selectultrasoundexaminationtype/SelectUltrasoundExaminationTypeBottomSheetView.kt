package com.medical.doglyad.ai.module.selectultrasoundexaminationtype

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.view.SectionHeaderView
import com.medical.doglyad.ai.ui.*
import kotlinx.coroutines.flow.first

@OptIn(
    ExperimentalFoundationApi::class,
)
@Composable
fun SelectUltrasoundExaminationTypeBottomSheetView(
    viewModel: SelectUltrasoundExaminationTypeViewModel,
) {
    val theme = DTheme.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val sections =
        remember(
            state,
        ) {
            viewModel.sections
        }
    val listState = rememberLazyListState()
    val isScrollEnd = LocalDPreviewScrollEnd.current
    val count = sections.sumOf { it.items.size + 2 }
    DBottomSheet(
        title =
            viewModel.l10n[
                    L10NKey.ultrasoundExaminationTypeTitle],
        onDismiss = viewModel::onTapBack,
        fraction = 0.8,
        content = { toolbarInset, bottomInset ->
            LaunchedEffect(
                isScrollEnd,
                count,
                toolbarInset,
                bottomInset,
            ) {
                if (isScrollEnd && count > 0) {
                    snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it == count }
                    listState.scrollToItem(
                        count - 1,
                    )
                }
            }
            LazyColumn(
                modifier =
                    Modifier.fillMaxSize()
                        .padding(
                            top = toolbarInset,
                        )
                        .testTag(
                            "examinationType.list",
                        ),
                state = listState,
                contentPadding =
                    PaddingValues(
                        start = theme.size.s16,
                        end = theme.size.s16,
                        top = theme.size.s16,
                        bottom = bottomInset + theme.size.s16,
                    ),
            ) {
                sections.forEach { section ->
                    stickyHeader(
                        key = "header.${section.id}",
                    ) {
                        SectionHeaderView(
                            section.title,
                        )
                    }
                    items(
                        section.items,
                        key = { it.id },
                    ) { item ->
                        Box(
                            Modifier.padding(
                                bottom = theme.size.s4,
                            ),
                        ) {
                            DListButtonCard(
                                title = item.type.title,
                                action = {
                                    viewModel.onTypeTap(
                                        item.type,
                                    )
                                },
                                isSelected =
                                    viewModel.isSelected(
                                        item.type,
                                    ),
                                accessibilityIdentifier =
                                    "examinationType.${item.type.id}",
                            )
                        }
                    }
                    item(
                        key = "footer.${section.id}",
                    ) {
                        Spacer(
                            Modifier.height(
                                    theme.size.s12,
                                )
                                .fillMaxWidth()
                                .then(
                                    if (section.id == sections.last().id)
                                        Modifier.testTag(
                                            "examinationType.end",
                                        )
                                    else Modifier,
                                ),
                        )
                    }
                }
            }
        },
        bottom = {
            DText(
                viewModel.l10n[
                        L10NKey
                            .ultrasoundExaminationTypeAddingDescription],
                theme.typography.textSmall,
                color = theme.color.grayscalePlacehold,
                alignment = TextAlign.Center,
                modifier =
                    Modifier.fillMaxWidth()
                        .padding(
                            top = theme.size.s16,
                            start = theme.size.s16,
                            end = theme.size.s16,
                        ),
                accessibilityIdentifier =
                    "examinationType.addingDescription",
            )
        },
    )
}
