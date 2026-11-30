package com.medical.doglyad.ai.module.storageclearall

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "01 StorageClearAllDefaultState ConfirmDeletion",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun StorageClearAllPreview01() =
    StorageClearAllPreviewView(
        StorageClearAllDefaultState(),
    )
