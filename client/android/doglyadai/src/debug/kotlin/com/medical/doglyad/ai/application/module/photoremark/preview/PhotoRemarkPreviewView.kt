package com.medical.doglyad.ai.module.photoremark

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun PhotoRemarkPreviewView(
    state: PhotoRemarkStateInterface,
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
            PhotoRemarkViewModel(
                    arguments =
                        PhotoRemarkArguments(
                            "Очаговое образование",
                            "Гипоэхогенное образование с чёткими контурами. Размеры: 8 × 6 мм.",
                        ),
                    container = factory.container,
                    router = factory.router,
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
                        state,
                    )
                }
        }
    DThemeWrapperModifier {
        DMaterialSource(
            Modifier.fillMaxSize(),
        ) {
            DCardBackground(
                cornerRadius = 0.dp,
                color =
                    DTheme.current.color.grayscaleBackground,
                modifier = Modifier.fillMaxSize(),
            )
        }
        PhotoRemarkBottomSheetView(
            model,
        )
    }
}
