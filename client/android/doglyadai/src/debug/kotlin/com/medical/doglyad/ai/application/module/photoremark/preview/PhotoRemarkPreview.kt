package com.medical.doglyad.ai.module.photoremark

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "01 PhotoRemarkDefaultState ModelRemark",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PhotoRemarkPreview01() =
    PhotoRemarkPreviewView(
        PhotoRemarkDefaultState(),
    )
