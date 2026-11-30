package com.medical.doglyad.ai.module.storageclearspeechmodel

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name =
        "01 StorageClearSpeechModelDefaultState ConfirmModelDeletion",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun StorageClearSpeechModelPreview01() =
    StorageClearSpeechModelPreviewView(
        StorageClearSpeechModelDefaultState(),
    )
