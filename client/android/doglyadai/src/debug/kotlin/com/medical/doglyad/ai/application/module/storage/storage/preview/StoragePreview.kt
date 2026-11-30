package com.medical.doglyad.ai.module.storage

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import java.io.IOException

@Preview(
    name = "01 StorageInitialState StoredData",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun StoragePreview01() =
    StoragePreviewView(
        StorageInitialState(),
    )

@Preview(
    name = "02 StorageInitialState StoredData ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun StoragePreview02() =
    StoragePreviewView(
        StorageInitialState(),
        isScrollEnd = true,
    )

@Preview(
    name = "03 StorageInitialState SpeechModelNotDownloaded",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun StoragePreview03() =
    StoragePreviewView(
        StorageInitialState(),
        isSpeechModelAvailable = false,
    )

@Preview(
    name =
        "04 StorageInitialState SpeechModelNotDownloaded ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun StoragePreview04() =
    StoragePreviewView(
        StorageInitialState(),
        isScrollEnd = true,
        isSpeechModelAvailable = false,
    )

@Preview(
    name = "05 StorageErrorState ClearOperationFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun StoragePreview05() =
    StoragePreviewView(
        StorageErrorState(
            IOException(),
        ),
    )

@Preview(
    name =
        "06 StorageErrorState ClearOperationFailed ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun StoragePreview06() =
    StoragePreviewView(
        StorageErrorState(
            IOException(),
        ),
        isScrollEnd = true,
    )
