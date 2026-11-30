package com.medical.doglyad.ai.module.selecttemplate

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "01 SelectTemplateContentState SavedTemplates",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SelectTemplatePreview01() {
    SelectTemplatePreviewView()
}

@Preview(
    name =
        "02 SelectTemplateContentState SavedTemplates ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SelectTemplatePreview02() {
    SelectTemplatePreviewView(
        isScrollEnd = true,
    )
}
