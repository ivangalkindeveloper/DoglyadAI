package com.medical.doglyad.ai.module.selecttranscriptparser

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun SelectTranscriptParserPreviewView(
    isLocalAvailable: Boolean = true,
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
            isLocalAvailable,
        ) {
            SelectTranscriptParserViewModel(
                    arguments =
                        SelectTranscriptParserArguments(
                            TranscriptParserType.server,
                        ) {},
                    getGeminiNanoAvailability = {
                        isLocalAvailable
                    },
                    container = factory.container,
                    router = factory.router,
                    messager = factory.messager,
                    getSettingsAI = factory.getSettingsAI,
                    getSubscriptionStatus =
                        factory.getSubscriptionStatus,
                    observeSubscriptionStatus =
                        factory.observeSubscriptionStatus,
                    onSubscriptionStatusUpdated =
                        factory.onSubscriptionStatusUpdated,
                    onRefreshSubscriptionStatus =
                        factory.onRefreshSubscriptionStatus,
                )
                .apply {
                    preparePreview(
                        SelectTranscriptParserDefaultState(
                            isLocalAvailable,
                        ),
                    )
                }
        }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDPreviewScrollEnd provides isScrollEnd,
        ) {
            SelectTranscriptParserBottomSheetView(
                model,
            )
        }
    }
}
