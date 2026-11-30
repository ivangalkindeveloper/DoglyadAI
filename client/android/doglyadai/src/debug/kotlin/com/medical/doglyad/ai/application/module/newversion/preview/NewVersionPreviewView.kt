package com.medical.doglyad.ai.module.newversion

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory
import com.medical.doglyad.ai.utility.store.StoreFactory
import com.medical.doglyad.ai.utility.store.StoreType

@Composable
fun NewVersionPreviewView(
    state: NewVersionDefaultState,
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
            NewVersionViewModel(
                    openURL = {},
                    storeFactory =
                        StoreFactory {
                            when (state.store) {
                                StoreType.ruStore -> "ru.vk.store"
                                StoreType.googlePlay -> "com.android.vending"
                                null -> null
                            }
                        },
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
    CompositionLocalProvider(
        LocalContext provides factory.localizedContext,
        LocalConfiguration provides
            factory.localizedContext.resources.configuration,
    ) {
        DThemeWrapperModifier {
            NewVersionScreenView(
                model,
            )
        }
    }
}
