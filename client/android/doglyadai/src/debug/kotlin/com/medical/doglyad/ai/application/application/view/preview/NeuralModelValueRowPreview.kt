package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.utility.modifier.PreviewableModifier

@Preview(
    name = "01 NeuralModelValueRowView ModelName",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun NeuralModelValueRowPreview01() {
    PreviewableModifier { fixture ->
        Box(
            Modifier.padding(
                16.dp,
            ),
        ) {
            NeuralModelValueRowView(
                fixture.l10n[
                        L10NKey.settingsAICardModelLabel],
                fixture.neuralModel.title,
            )
        }
    }
}

@Preview(
    name = "02 NeuralModelValueRowView NumericValue",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun NeuralModelValueRowPreview02() {
    PreviewableModifier { fixture ->
        Box(
            Modifier.padding(
                16.dp,
            ),
        ) {
            NeuralModelValueRowView(
                fixture.l10n[
                        L10NKey
                            .neuralModelCardAvailableRequestsLabel],
                "30",
            )
        }
    }
}
