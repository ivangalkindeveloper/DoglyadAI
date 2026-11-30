package com.medical.doglyad.ai.module.selecttemplate

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun SelectTemplatePreviewView(
    isScrollEnd: Boolean = false,
) {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    val model = remember {
        SelectTemplateViewModel(
                arguments =
                    SelectTemplateArguments(
                        factory.templates,
                        null,
                        {},
                    ),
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
                    state.value,
                )
            }
    }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDPreviewScrollEnd provides isScrollEnd,
        ) {
            SelectTemplateBottomSheetView(
                model,
            )
        }
    }
}
