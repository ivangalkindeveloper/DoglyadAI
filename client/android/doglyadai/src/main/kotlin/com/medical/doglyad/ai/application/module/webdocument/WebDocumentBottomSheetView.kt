package com.medical.doglyad.ai.module.webdocument

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.view.ErrorBodyView
import com.medical.doglyad.ai.ui.*

internal val LocalWebDocumentViewModel =
    staticCompositionLocalOf<WebDocumentViewModel> {
        error(
            "WebDocumentViewModel missing",
        )
    }

@Composable
fun WebDocumentBottomSheetView(
    viewModel: WebDocumentViewModel,
    previewHTML: String? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val size = DTheme.current.size
    CompositionLocalProvider(
        LocalWebDocumentViewModel provides viewModel,
    ) {
        DBottomSheet(
            title = viewModel.title,
            onDismiss = viewModel::onTapBack,
            fraction = 0.8,
            bottom = { WebDocumentBottomView() },
            content = { toolbarHeight, bottomHeight ->
                when (state) {
                    is WebDocumentErrorState ->
                        Box(
                            Modifier.fillMaxSize()
                                .padding(
                                    top = toolbarHeight,
                                    bottom = bottomHeight,
                                )
                                .padding(
                                    size.s16,
                                )
                                .testTag(
                                    "webDocument.failed",
                                ),
                            contentAlignment =
                                Alignment.Center,
                        ) {
                            ErrorBodyView(
                                viewModel.l10n[
                                        L10NKey
                                            .errorUnknownDescription],
                            )
                        }
                    is WebDocumentLoadingState,
                    is WebDocumentSuccessState ->
                        WebDocumentContentView(
                            state,
                            toolbarHeight,
                            bottomHeight,
                            previewHTML,
                        )
                }
            },
        )
    }
}
