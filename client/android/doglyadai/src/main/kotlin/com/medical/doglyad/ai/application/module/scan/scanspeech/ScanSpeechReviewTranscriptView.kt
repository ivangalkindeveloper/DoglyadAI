package com.medical.doglyad.ai.module.scanspeech

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.speech.*
import com.medical.doglyad.ai.ui.*

@Composable
fun ScanSpeechReviewTranscriptView(
    isTranscriptFocused: MutableState<Boolean?>,
    toolbarHeight: Dp,
    bottomHeight: Dp,
) {
    val viewModel = LocalScanSpeechViewModel.current
    val theme = DTheme.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isProcessing =
        when (state) {
            is ScanSpeechReviewParsingLoadingState -> true
            else -> false
        }
    DScrollVStack(
        padding =
            PaddingValues(
                start = theme.size.s16,
                end = theme.size.s16,
                top = toolbarHeight + theme.size.s16,
                bottom = bottomHeight + theme.size.s16,
            ),
        content = {
            DText(
                viewModel.transcriptStatusDescription,
                theme.typography.textSmall,
                theme.color.grayscaleBackgroundWeak,
            )
            DTextField<Boolean>(
                controller =
                    viewModel.transcriptTextController,
                title =
                    viewModel.l10n[
                            L10NKey
                                .scanSpeechReviewFieldTitle],
                placeholder =
                    viewModel.l10n[
                            L10NKey
                                .scanSpeechReviewFieldPlaceholder],
                focus =
                    DTextFieldFocus(
                        true,
                        isTranscriptFocused,
                    ),
                mode =
                    DTextFieldMultiLineMode(
                        6..14,
                    ),
                isDisabled = isProcessing,
                accessibilityIdentifier =
                    "scanSpeech.transcript",
            )
        },
    )
}
