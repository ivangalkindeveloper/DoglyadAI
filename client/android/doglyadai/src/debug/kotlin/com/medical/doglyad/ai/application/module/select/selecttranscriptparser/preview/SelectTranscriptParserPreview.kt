package com.medical.doglyad.ai.module.selecttranscriptparser

import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Preview(
    name =
        "01 SelectTranscriptParserDefaultState AvailableParsers",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectTranscriptParserPreview01() =
    SelectTranscriptParserPreviewView(
        isLocalAvailable = true,
        isScrollEnd = false,
    )

@Preview(
    name =
        "02 SelectTranscriptParserDefaultState AvailableParsers ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectTranscriptParserPreview02() =
    SelectTranscriptParserPreviewView(
        isLocalAvailable = true,
        isScrollEnd = true,
    )

@Preview(
    name =
        "03 SelectTranscriptParserDefaultState LocalEngineUnavailable",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectTranscriptParserPreview03() =
    SelectTranscriptParserPreviewView(
        isLocalAvailable = false,
        isScrollEnd = false,
    )

@Preview(
    name =
        "04 SelectTranscriptParserDefaultState LocalEngineUnavailable ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectTranscriptParserPreview04() =
    SelectTranscriptParserPreviewView(
        isLocalAvailable = false,
        isScrollEnd = true,
    )
