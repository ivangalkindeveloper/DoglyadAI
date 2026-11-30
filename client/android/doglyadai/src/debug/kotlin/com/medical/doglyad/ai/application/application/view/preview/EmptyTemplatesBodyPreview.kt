package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.utility.modifier.PreviewableModifier

@Preview(
    name = "01 EmptyTemplatesBodyView EmptyCatalog",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun EmptyTemplatesBodyPreview01() {
    PreviewableModifier { fixture ->
        Box(
            Modifier.padding(
                16.dp,
            ),
        ) {
            EmptyTemplatesBodyView(
                fixture.l10n[
                        L10NKey.templateListEmptyDescription],
            )
        }
    }
}
