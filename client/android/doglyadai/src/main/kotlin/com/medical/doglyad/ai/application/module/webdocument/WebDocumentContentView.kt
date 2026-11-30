package com.medical.doglyad.ai.module.webdocument

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.medical.doglyad.ai.ui.*

@Composable
fun WebDocumentContentView(
    state: WebDocumentStateInterface,
    topInset: Dp,
    bottomInset: Dp,
    previewHTML: String? = null,
) {
    val viewModel = LocalWebDocumentViewModel.current
    val theme = DTheme.current
    Box(
        Modifier.fillMaxSize(),
    ) {
        WebDocumentBottomSheetWebView(
            viewModel.url,
            topInset.value,
            bottomInset.value,
            onLoaded = {
                viewModel.onDocumentLoaded(
                    state,
                )
            },
            onFailed = {
                viewModel.onDocumentFailed(
                    it,
                    state,
                )
            },
            stateIdentifier =
                viewModel.documentStateIdentifier,
            html = previewHTML,
            language = viewModel.l10n.locale.language,
        )
        when (state) {
            is WebDocumentLoadingState ->
                Box(
                    Modifier.fillMaxSize()
                        .background(
                            theme.color
                                .grayscaleBackgroundWeak,
                        ),
                ) {
                    DScrollVStack(
                        spacing = theme.size.s24,
                        padding =
                            PaddingValues(
                                top =
                                    topInset +
                                        theme.size.s16,
                                bottom =
                                    bottomInset +
                                        theme.size.s16,
                                start = theme.size.s16,
                                end = theme.size.s16,
                            ),
                        content = {
                            repeat(
                                3,
                            ) {
                                Column(
                                    verticalArrangement =
                                        Arrangement.spacedBy(
                                            theme.size.s16,
                                        ),
                                ) {
                                    DShimmerTextLines(
                                        lineHeight =
                                            theme.size.s24,
                                        lineWidths =
                                            listOf(
                                                0.65f,
                                            ),
                                    )
                                    DShimmerTextLines(
                                        lineHeight =
                                            theme.size.s20,
                                        lineWidths =
                                            listOf(
                                                0.9f,
                                                0.75f,
                                                0.86f,
                                                0.58f,
                                                0.8f,
                                            ),
                                    )
                                }
                            }
                        },
                    )
                }
            is WebDocumentSuccessState,
            is WebDocumentErrorState -> Unit
        }
    }
}
