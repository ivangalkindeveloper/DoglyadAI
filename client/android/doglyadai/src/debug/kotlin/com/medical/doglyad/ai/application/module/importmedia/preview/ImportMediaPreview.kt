package com.medical.doglyad.ai.module.importmedia

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "01 ImportMediaDefaultState MediaSources",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ImportMediaPreview01() =
    ImportMediaPreviewView(
        ImportMediaDefaultState(),
    )
