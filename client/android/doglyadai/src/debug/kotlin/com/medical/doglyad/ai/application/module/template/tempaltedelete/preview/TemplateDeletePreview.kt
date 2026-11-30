package com.medical.doglyad.ai.module.templatedelete

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.ui.*

@Preview(
    name = "01 TemplateDeleteDefaultState ConfirmDeletion",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun TemplateDeletePreview01() {
    TemplateDeletePreviewView(
        TemplateDeleteDefaultState(),
        isScrollEnd = false,
    )
}
