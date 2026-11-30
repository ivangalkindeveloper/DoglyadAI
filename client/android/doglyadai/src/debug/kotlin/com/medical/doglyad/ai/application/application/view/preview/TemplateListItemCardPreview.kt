package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.utility.modifier.PreviewableModifier

@Preview(
    name = "01 TemplateListItemCardView UnselectedTemplate",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun TemplateListItemCardPreview01() {
    PreviewableModifier { fixture ->
        Box(
            Modifier.padding(
                16.dp,
            ),
        ) {
            TemplateListItemCardView(
                fixture.template,
                {},
            )
        }
    }
}

@Preview(
    name = "02 TemplateListItemCardView SelectedTemplate",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun TemplateListItemCardPreview02() {
    PreviewableModifier { fixture ->
        Box(
            Modifier.padding(
                16.dp,
            ),
        ) {
            TemplateListItemCardView(
                fixture.template,
                {},
                isSelected = true,
            )
        }
    }
}
