package com.medical.doglyad.ai.module.worksettings

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun WorkSettingsPreviewView(
    state: WorkSettingsStateInterface,
    isNeedPatientConsent: Boolean = true,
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
            isNeedPatientConsent,
        ) {
            WorkSettingsViewModel(
                    getInitialEmail = {
                        "doctor@example.com"
                    },
                    getInitialIsNeedPatientConsent = {
                        isNeedPatientConsent
                    },
                    getInitialIsRecommendationsIncluded = {
                        true
                    },
                    getInitialIsPhotoRemarks = { true },
                    getInitialIsDescriptionRemarks = {
                        true
                    },
                    onSaved = { _, _, _, _, _ ->
                        error(
                            "Fixed preview must not write",
                        )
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
                WorkSettingsScreenView(
                    model,
                )
                when (state) {
                    is WorkSettingsErrorState ->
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
                    is WorkSettingsInitialState -> Unit
                }
            }
        }
    }
}
