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

internal val LocalScanSpeechViewModel =
    staticCompositionLocalOf<ScanSpeechViewModel> {
        error(
            "ScanSpeechViewModel is required",
        )
    }

@Composable
fun ScanSpeechBottomSheetView(
    viewModel: ScanSpeechViewModel,
) {
    val isTranscriptFocused = remember {
        mutableStateOf<Boolean?>(
            null,
        )
    }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val fraction =
        when (state) {
            is ScanSpeechReviewTranscriptState,
            is ScanSpeechReviewParsingLoadingState,
            is ScanSpeechReviewProposalState -> .9
            else -> .5
        }
    CompositionLocalProvider(
        LocalScanSpeechViewModel provides viewModel,
        LocalL10N provides viewModel.l10n,
    ) {
        DBottomSheet(
            type = DBottomSheetType.blur,
            title = viewModel.l10n[L10NKey.scanSpeechTitle],
            fraction = fraction,
            onDismiss = viewModel::onTapBack,
            content = { toolbarHeight, bottomHeight ->
                ScanSpeechContentStateView(
                    toolbarHeight,
                    bottomHeight,
                    isTranscriptFocused,
                )
            },
            bottom = {
                Column {
                    ScanSpeechBottomView()
                    if (isTranscriptFocused.value != null)
                        DToolbar(
                            onTapDone = {
                                isTranscriptFocused.value = null
                                focusManager.clearFocus()
                            },
                        )
                }
            },
        )
    }
}
