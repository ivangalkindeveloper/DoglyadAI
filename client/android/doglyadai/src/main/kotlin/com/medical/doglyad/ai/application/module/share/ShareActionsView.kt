package com.medical.doglyad.ai.module.share

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun ShareActionsView(
    toolbarHeight: Dp,
) {
    val viewModel = LocalShareViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isProcessing =
        when (state) {
            is ShareLoadingState -> true
            else -> false
        }
    val theme = DTheme.current
    val context = LocalContext.current
    Column(
        Modifier.padding(
            top = toolbarHeight + theme.size.s16,
            start = theme.size.s16,
            end = theme.size.s16,
        ),
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
    ) {
        ShareWorkEmailButtonView(
            isProcessing,
        )
        ShareEmailButtonView(
            isProcessing,
        )
        DListButton(
            com.medical.doglyad.ai.ui.R.drawable.copy,
            viewModel.l10n[L10NKey.buttonCopy],
            action = {
                viewModel.onTapCopy(
                    context,
                )
            },
            isDisabled = isProcessing,
            accessibilityIdentifier = "share.copy",
        )
        DListButton(
            com.medical.doglyad.ai.ui.R.drawable.export,
            viewModel.l10n[L10NKey.buttonShare],
            shareItem = viewModel.shareMessage,
            isDisabled = isProcessing,
            accessibilityIdentifier = "share.external",
        )
        Spacer(
            Modifier.weight(
                1f,
            ),
        )
    }
}
