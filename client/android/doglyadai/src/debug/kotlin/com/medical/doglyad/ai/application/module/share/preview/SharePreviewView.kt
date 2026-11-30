package com.medical.doglyad.ai.module.share

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.*

@Composable
fun SharePreviewView(
    state: ShareStateInterface,
    userEmail: String? = "doctor@example.com",
    availability: SubscriptionFeatureAvailability =
        SubscriptionFeatureAvailability.available,
) {
    val context = LocalContext.current
    val factory =
        remember(
            userEmail,
        ) {
            ModulePreviewFactory(
                context,
                userEmail = userEmail,
            )
        }
    val model =
        remember(
            state,
            availability,
            factory,
        ) {
            val status =
                factory.subscription.copy(
                    entitlement =
                        factory.subscription.entitlement
                            .copy(
                                sendingReportByEmail =
                                    availability,
                            ),
                )
            ShareViewModel(
                    arguments =
                        ShareArguments(
                            UltrasoundExaminationReportPreviewFactory
                                .makeReport(),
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
                    getUserEmail = {
                        factory.getUserSettings().email
                    },
                )
                .apply {
                    onSubscriptionChanged(
                        status,
                    )
                    preparePreview(
                        state,
                    )
                }
        }
    LaunchedEffect(
        model,
    ) {
        when (state) {
            is ShareErrorState ->
                factory.messager.show(
                    DMessageType.error,
                    factory.l10n[L10NKey.errorUnknownTitle],
                    factory.l10n[
                            L10NKey.errorUnknownDescription],
                )
            else -> Unit
        }
    }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDMessager provides factory.messager,
        ) {
            ShareBottomSheetView(
                model,
            )
        }
    }
}
