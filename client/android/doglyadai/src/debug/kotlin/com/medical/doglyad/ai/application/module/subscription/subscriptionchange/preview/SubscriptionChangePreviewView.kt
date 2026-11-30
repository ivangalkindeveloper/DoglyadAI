package com.medical.doglyad.ai.module.subscriptionchange

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun SubscriptionChangePreviewView(
    source: SubscriptionSource,
) {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    val model =
        remember(
            source,
        ) {
            SubscriptionChangeViewModel(
                    arguments =
                        SubscriptionChangeArguments(
                            source,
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
                        SubscriptionChangeDefaultState(),
                    )
                }
        }
    DThemeWrapperModifier {
        SubscriptionChangeBottomSheetView(
            model,
        )
    }
}
