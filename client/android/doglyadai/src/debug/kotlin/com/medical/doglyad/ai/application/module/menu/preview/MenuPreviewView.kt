package com.medical.doglyad.ai.module.menu

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun MenuPreviewView(
    state: MenuStateInterface = MenuContentState(),
    reportsCount: Int? = 12,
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
            reportsCount,
        ) {
            MenuViewModel(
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
                        state.copy(
                            reportsCount,
                        ),
                    )
                }
        }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDPreviewScrollEnd provides isScrollEnd,
        ) {
            MenuScreenView(
                model,
            )
        }
    }
}
