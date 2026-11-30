package com.medical.doglyad.ai.utility.modifier

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.LocalL10N
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun PreviewableModifier(
    content: @Composable (ModulePreviewFactory) -> Unit,
) {
    val context = LocalContext.current
    val fixture =
        remember(
            context,
        ) {
            ModulePreviewFactory(
                context,
            )
        }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalContext provides fixture.localizedContext,
            LocalL10N provides fixture.l10n,
            LocalDMessager provides fixture.messager,
        ) {
            content(
                fixture,
            )
        }
    }
}
