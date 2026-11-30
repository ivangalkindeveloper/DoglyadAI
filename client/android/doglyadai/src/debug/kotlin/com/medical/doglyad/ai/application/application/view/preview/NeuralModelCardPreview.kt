package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.utility.modifier.PreviewableModifier

@Preview(
    name = "01 NeuralModelCardView RequestsAvailable",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun NeuralModelCardPreview01() {
    PreviewableModifier { fixture ->
        Box(
            Modifier.padding(
                16.dp,
            ),
        ) {
            NeuralModelCardView(
                fixture.neuralModel.title,
                30,
                {},
            )
        }
    }
}

@Preview(
    name = "02 NeuralModelCardView DailyLimitReached",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun NeuralModelCardPreview02() {
    PreviewableModifier { fixture ->
        Box(
            Modifier.padding(
                16.dp,
            ),
        ) {
            NeuralModelCardView(
                fixture.neuralModel.title,
                0,
                {},
            )
        }
    }
}
