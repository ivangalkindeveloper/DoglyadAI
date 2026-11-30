package com.medical.doglyad.ai.module.selectneuralmodel

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name =
        "01 SelectNeuralModelInitialState AvailableModels",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SelectNeuralModelPreview01() {
    SelectNeuralModelPreviewView()
}

@Preview(
    name =
        "02 SelectNeuralModelInitialState AvailableModels ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SelectNeuralModelPreview02() {
    SelectNeuralModelPreviewView(
        isScrollEnd = true,
    )
}
