package com.medical.doglyad.ai.module.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun OnBoardingPreviewView(
    state: OnBoardingStateInterface,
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
            OnBoardingViewModel(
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
                        state,
                    )
                }
        }
    LaunchedEffect(
        state,
    ) {
        if (state is OnBoardingErrorState) {
            factory.messager.show(
                DMessageType.error,
                factory.l10n[L10NKey.errorUnknownTitle],
                factory.l10n[L10NKey.errorUnknownDescription],
            )
        } else factory.messager.hide()
    }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDMessager provides factory.messager,
            LocalDMessagePersistence provides true,
        ) {
            OnBoardingScreenView(
                model,
            )
            DMessageView(
                factory.messager,
            )
        }
    }
}
