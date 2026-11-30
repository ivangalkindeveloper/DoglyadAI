package com.medical.doglyad.ai.module.templateadd

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DPreviewFocusModifier

@Preview(
    name = "01 TemplateAddInitialState EditableForm",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateAddPreview01() {
    TemplateAddPreviewView(
        TemplateAddInitialState(),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "02 TemplateAddInitialState EditableForm ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateAddPreview02() {
    TemplateAddPreviewView(
        TemplateAddInitialState(),
        isScrollEnd = true,
    )
}

@Preview(
    name = "03 TemplateAddInitialState FocusedName",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateAddPreview03() {
    DPreviewFocusModifier(
        TemplateAddFocus.name,
    ) {
        TemplateAddPreviewView(
            TemplateAddInitialState(),
            isScrollEnd = false,
        )
    }
}

@Preview(
    name = "04 TemplateAddInitialState FocusedContent",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateAddPreview04() {
    DPreviewFocusModifier(
        TemplateAddFocus.content,
    ) {
        TemplateAddPreviewView(
            TemplateAddInitialState(),
            isScrollEnd = false,
        )
    }
}

@Preview(
    name = "05 TemplateAddErrorState TemplateSaveFailed",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateAddPreview05() {
    TemplateAddPreviewView(
        TemplateAddErrorState(
            java.io.IOException(
                "Offline preview",
            ),
        ),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "06 TemplateAddErrorState TemplateSaveFailed ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateAddPreview06() {
    TemplateAddPreviewView(
        TemplateAddErrorState(
            java.io.IOException(
                "Offline preview",
            ),
        ),
        isScrollEnd = true,
    )
}
