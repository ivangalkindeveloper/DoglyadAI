package com.medical.doglyad.ai.module.scanspeech

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.*

@Composable
fun ScanSpeechPreviewView(
    state: ScanSpeechStateInterface,
    isScrollEnd: Boolean = false,
) {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    val model =
        remember(
            state,
        ) {
            ScanSpeechTranscriptPreviewFixture()
                .makeViewModel(
                    context,
                    factory,
                    state,
                )
        }
    LaunchedEffect(
        model,
    ) {
        when (state) {
            is ScanSpeechModelPreparationErrorState,
            is ScanSpeechTranscriptionErrorState ->
                factory.messager.show(
                    DMessageType.error,
                    factory.l10n[L10NKey.errorUnknownTitle],
                    factory.l10n[
                            L10NKey.errorUnknownDescription],
                )
            else -> Unit
        }
    }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDPreviewScrollEnd provides isScrollEnd,
            LocalDMessager provides factory.messager,
        ) {
            ScanSpeechBottomSheetView(
                model,
            )
        }
    }
}
