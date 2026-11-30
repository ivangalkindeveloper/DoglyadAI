package com.medical.doglyad.ai.module.storageclearprotocols

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name =
        "01 StorageClearProtocolsDefaultState ConfirmDeletion",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun StorageClearProtocolsPreview01() =
    StorageClearProtocolsPreviewView(
        StorageClearProtocolsDefaultState(),
    )
