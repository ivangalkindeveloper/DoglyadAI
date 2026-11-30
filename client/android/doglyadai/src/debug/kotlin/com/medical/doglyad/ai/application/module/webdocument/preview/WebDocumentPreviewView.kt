package com.medical.doglyad.ai.module.webdocument

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun WebDocumentPreviewView(
    state: WebDocumentStateInterface,
    document: WebDocumentPreviewDocument =
        WebDocumentPreviewDocument.privacyPolicy,
    isScrollEnd: Boolean = false,
) {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    val html =
        remember(
            document,
        ) {
            document.html(
                context,
            )
        }
    val model =
        remember(
            state,
            document,
        ) {
            WebDocumentViewModel(
                    arguments =
                        document.arguments(
                            factory.container,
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
                        state,
                    )
                }
        }
    LaunchedEffect(
        state,
    ) {
        if (state is WebDocumentErrorState) {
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
            CompositionLocalProvider(
                LocalDPreviewScrollEnd provides isScrollEnd,
            ) {
                WebDocumentBottomSheetView(
                    model,
                    html,
                )
            }
        }
    }
}
