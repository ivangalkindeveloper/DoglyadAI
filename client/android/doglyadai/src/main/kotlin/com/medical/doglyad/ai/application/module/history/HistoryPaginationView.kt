package com.medical.doglyad.ai.module.history

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.view.ErrorPaginationView
import kotlinx.coroutines.flow.first

@Composable
fun HistoryPaginationView() {
    val viewModel = LocalHistoryViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = LocalHistoryListState.current
    when (state) {
        is HistoryErrorState ->
            ErrorPaginationView(
                viewModel.l10n[
                        L10NKey.errorUnknownDescription],
                viewModel::onOffsetAppear,
            )
        else ->
            if (viewModel.nextOffset != null) {
                Spacer(
                    Modifier.height(
                        1.dp,
                    ),
                )
                LaunchedEffect(
                    viewModel.nextOffset,
                ) {
                    snapshotFlow {
                            listState.layoutInfo.visibleItemsInfo.any { it.key == "pagination" }
                        }
                        .first { it }
                    viewModel.onOffsetAppear()
                }
            }
    }
}
