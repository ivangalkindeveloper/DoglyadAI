package com.medical.doglyad.ai.module.settingsai

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.domain.TranscriberType
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun SettingsAIPreviewView(
    state: SettingsAIStateInterface,
    transcriberType: TranscriberType? = null,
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
            transcriberType,
        ) {
            SettingsAIViewModel(
                    getInitialIsMarkdown = { true },
                    getInitialTemperature = { .2 },
                    getInitialMaxTokens = { 2048 },
                    onNeuralModelSelected = {},
                    onSettingsSaved = { _, _, _, _, _ -> },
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
                    getInitialNeuralModel = {
                        factory.ultrasound.neuralModel
                    },
                )
                .apply {
                    if (transcriberType != null) this.transcriberType = transcriberType
                    preparePreview(
                        state,
                    )
                }
        }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDPreviewScrollEnd provides isScrollEnd,
        ) {
            Box(
                Modifier.fillMaxSize(),
            ) {
                SettingsAIScreenView(
                    model,
                )
                when (state) {
                    is SettingsAIErrorState ->
                        Box(
                            Modifier.statusBarsPadding()
                                .padding(
                                    DTheme.current.size.s16,
                                ),
                        ) {
                            DMessageCard(
                                DMessageType.error,
                                factory.l10n[
                                        L10NKey
                                            .errorUnknownTitle],
                                factory.l10n[
                                        L10NKey
                                            .errorUnknownDescription],
                            )
                        }
                    is SettingsAIInitialState -> Unit
                }
            }
        }
    }
}
