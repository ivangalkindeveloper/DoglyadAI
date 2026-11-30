package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.utility.modifier.PreviewableModifier

@Preview(
    name = "01 SettingsAICardView DefaultPreferences",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun SettingsAICardPreview01() {
    PreviewableModifier { fixture ->
        Box(
            Modifier.padding(
                16.dp,
            ),
        ) {
            SettingsAICardView(
                fixture.container.initialSettingsAI,
                {},
            )
        }
    }
}

@Preview(
    name = "02 SettingsAICardView MarkdownEnabled",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun SettingsAICardPreview02() {
    PreviewableModifier { fixture ->
        Box(
            Modifier.padding(
                16.dp,
            ),
        ) {
            SettingsAICardView(
                fixture.container.initialSettingsAI.copy(
                    isMarkdown = true,
                ),
                {},
            )
        }
    }
}
