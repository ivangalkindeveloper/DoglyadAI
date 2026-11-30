package com.medical.doglyad.ai.module.webdocument

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun WebDocumentBottomView() {
    val viewModel = LocalWebDocumentViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (state) {
        is WebDocumentErrorState ->
            Box(
                Modifier.padding(
                    DTheme.current.size.s16,
                ),
            ) {
                DButton(
                    title =
                        viewModel.l10n[L10NKey.buttonRetry],
                    action = viewModel::onTapRetry,
                    accessibilityIdentifier =
                        "webDocument.retry",
                )
            }
        is WebDocumentLoadingState,
        is WebDocumentSuccessState -> Unit
    }
}
