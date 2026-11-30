package com.medical.doglyad.ai.module.templateedit

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DPreviewFocusModifier

@Preview(
    name =
        "01 TemplateEditInitializationErrorState TemplateReadFailed",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateEditPreview01() {
    TemplateEditPreviewView(
        TemplateEditInitializationErrorState(
            java.io.IOException(
                "Offline preview",
            ),
        ),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "02 TemplateEditInitializationErrorState TemplateReadFailed ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateEditPreview02() {
    TemplateEditPreviewView(
        TemplateEditInitializationErrorState(
            java.io.IOException(
                "Offline preview",
            ),
        ),
        isScrollEnd = true,
    )
}

@Preview(
    name = "03 TemplateEditInitialState EditableTemplate",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateEditPreview03() {
    TemplateEditPreviewView(
        TemplateEditInitialState(),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "04 TemplateEditInitialState EditableTemplate ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateEditPreview04() {
    TemplateEditPreviewView(
        TemplateEditInitialState(),
        isScrollEnd = true,
    )
}

@Preview(
    name = "05 TemplateEditInitialState FocusedName",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateEditPreview05() {
    DPreviewFocusModifier(
        TemplateEditFocus.name,
    ) {
        TemplateEditPreviewView(
            TemplateEditInitialState(),
            isScrollEnd = false,
        )
    }
}

@Preview(
    name = "06 TemplateEditInitialState FocusedContent",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateEditPreview06() {
    DPreviewFocusModifier(
        TemplateEditFocus.content,
    ) {
        TemplateEditPreviewView(
            TemplateEditInitialState(),
            isScrollEnd = false,
        )
    }
}

@Preview(
    name =
        "07 TemplateEditErrorState TemplateOperationFailed",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateEditPreview07() {
    TemplateEditPreviewView(
        TemplateEditErrorState(
            java.io.IOException(
                "Offline preview",
            ),
        ),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "08 TemplateEditErrorState TemplateOperationFailed ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun TemplateEditPreview08() {
    TemplateEditPreviewView(
        TemplateEditErrorState(
            java.io.IOException(
                "Offline preview",
            ),
        ),
        isScrollEnd = true,
    )
}
