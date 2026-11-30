package com.medical.doglyad.ai.module.subscriptionautorenewaldisabling

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun SubscriptionAutoRenewalDisablingPreviewView(
    state: SubscriptionAutoRenewalDisablingStateInterface,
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
            SubscriptionAutoRenewalDisablingViewModel(
                    arguments =
                        SubscriptionAutoRenewalDisablingArguments(),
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
                    disableAutoRenewal = {
                        factory.onSetAutoRenewal(
                            false,
                        )
                    },
                )
                .apply {
                    preparePreview(
                        state,
                    )
                }
        }
    DThemeWrapperModifier {
        SubscriptionAutoRenewalDisablingBottomSheetView(
            model,
        )
    }
}
