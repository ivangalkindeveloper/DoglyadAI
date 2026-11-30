package com.medical.doglyad.ai.module.selecttranscriber

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun SelectTranscriberPreviewView(
    isLocalAvailable: Boolean = true,
    isScrollEnd: Boolean = false,
    isWhisperKitAvailable: Boolean = true,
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
            SelectTranscriberViewModel(
                    arguments =
                        SelectTranscriberArguments(
                            TranscriberType.speechRecognizer,
                        ) {},
                    getAvailableAndroidEngine = { null },
                    getIsWhisperKitAvailable = { false },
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
                        SelectTranscriberInitialState(
                            buildList {
                                if (isWhisperKitAvailable)
                                    add(
                                        TranscriberType
                                            .whisperKit,
                                    )
                                if (isLocalAvailable)
                                    add(
                                        TranscriberType
                                            .speechRecognizer,
                                    )
                                add(
                                    TranscriberType.tOne,
                                )
                            },
                        ),
                    )
                }
        }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDPreviewScrollEnd provides isScrollEnd,
        ) {
            SelectTranscriberBottomSheetView(
                model,
            )
        }
    }
}
