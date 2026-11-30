package com.medical.doglyad.ai.module.templateedit

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun TemplateEditPreviewView(
    state: TemplateEditStateInterface,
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
        ) {
            TemplateEditViewModel(
                    arguments =
                        TemplateEditArguments(
                            factory.template.id,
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
                    onSaveTemplate = { template ->
                        factory.onTemplateSaved(
                            template,
                        ) {}
                    },
                    onDeleteTemplate = { id ->
                        factory.onTemplateDeleted(
                            id,
                        ) {}
                    },
                )
                .apply {
                    nameTextController.setText(
                        factory.template.name,
                    )
                    templateTextController.setText(
                        factory.template.content,
                    )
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
                TemplateEditScreenView(
                    model,
                )
                when (state) {
                    is TemplateEditInitializationErrorState,
                    is TemplateEditErrorState ->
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
                    else -> Unit
                }
            }
        }
    }
}
