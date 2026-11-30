package com.medical.doglyad.ai.module.photolibrarypicker

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "01 PhotoLibraryPickerDefaultState PhotoLibrary",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PhotoLibraryPickerPreview01() =
    PhotoLibraryPickerPreviewView(
        PhotoLibraryPickerDefaultState(),
    )
