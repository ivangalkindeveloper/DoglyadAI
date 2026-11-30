package com.medical.doglyad.ai.module.history

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun HistoryBottomView() {
    val viewModel = LocalHistoryViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val (title, action) =
        when (state) {
            is HistoryErrorState ->
                Pair(
                    if (viewModel.sections.isEmpty()) L10NKey.buttonUpdate
                    else null,
                    viewModel::onTapRetry,
                )
            is HistoryEmptyState ->
                Pair(
                    L10NKey.buttonBack,
                    viewModel::onTapBack,
                )
            else ->
                Pair(
                    null,
                    viewModel::onTapBack,
                )
        }
    if (title != null) {
        Box(
            Modifier.padding(
                DTheme.current.size.s16,
            ),
        ) {
            DButton(
                title = viewModel.l10n[title],
                action = action,
                accessibilityIdentifier = "history.bottom",
            )
        }
    }
}
