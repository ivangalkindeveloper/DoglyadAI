package com.medical.doglyad.ai.module.selecttranscriber

import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Preview(
    name =
        "01 SelectTranscriberInitialState AvailableTranscribers",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectTranscriberPreview01() =
    SelectTranscriberPreviewView(
        isLocalAvailable = true,
        isScrollEnd = false,
    )

@Preview(
    name =
        "02 SelectTranscriberInitialState AvailableTranscribers ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectTranscriberPreview02() =
    SelectTranscriberPreviewView(
        isLocalAvailable = true,
        isScrollEnd = true,
    )

@Preview(
    name =
        "03 SelectTranscriberInitialState LocalEngineUnavailable",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectTranscriberPreview03() =
    SelectTranscriberPreviewView(
        isLocalAvailable = false,
        isScrollEnd = false,
    )

@Preview(
    name =
        "04 SelectTranscriberInitialState LocalEngineUnavailable ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectTranscriberPreview04() =
    SelectTranscriberPreviewView(
        isLocalAvailable = false,
        isScrollEnd = true,
    )

@Preview(
    name =
        "05 SelectTranscriberInitialState WhisperKitUnavailable",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectTranscriberPreview05() =
    SelectTranscriberPreviewView(
        isLocalAvailable = true,
        isScrollEnd = false,
        isWhisperKitAvailable = false,
    )

@Preview(
    name =
        "06 SelectTranscriberInitialState WhisperKitUnavailable ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectTranscriberPreview06() =
    SelectTranscriberPreviewView(
        isLocalAvailable = true,
        isScrollEnd = true,
        isWhisperKitAvailable = false,
    )

@Preview(
    name =
        "07 SelectTranscriberInitialState LocalEnginesUnavailable",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectTranscriberPreview07() =
    SelectTranscriberPreviewView(
        isLocalAvailable = false,
        isScrollEnd = false,
        isWhisperKitAvailable = false,
    )

@Preview(
    name =
        "08 SelectTranscriberInitialState LocalEnginesUnavailable ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectTranscriberPreview08() =
    SelectTranscriberPreviewView(
        isLocalAvailable = false,
        isScrollEnd = true,
        isWhisperKitAvailable = false,
    )
