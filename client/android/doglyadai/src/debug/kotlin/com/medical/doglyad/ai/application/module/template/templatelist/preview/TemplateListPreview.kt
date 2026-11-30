package com.medical.doglyad.ai.module.templatelist

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Preview(
    name = "01 TemplateListErrorState TemplatesReadFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun TemplateListPreview01() {
    TemplateListPreviewView(
        TemplateListErrorState(
            java.io.IOException(
                "Offline preview",
            ),
        ),
        isScrollEnd = false,
    )
}

@Preview(
    name = "02 TemplateListEmptyState NoSavedTemplates",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun TemplateListPreview02() {
    TemplateListPreviewView(
        TemplateListEmptyState(),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "03 TemplateListEmptyState NoSavedTemplates ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun TemplateListPreview03() {
    TemplateListPreviewView(
        TemplateListEmptyState(),
        isScrollEnd = true,
    )
}

@Preview(
    name = "04 TemplateListContentState SavedTemplates",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun TemplateListPreview04() {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    TemplateListPreviewView(
        TemplateListContentState(
            factory.templates,
        ),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "05 TemplateListContentState SavedTemplates ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun TemplateListPreview05() {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    TemplateListPreviewView(
        TemplateListContentState(
            factory.templates,
        ),
        isScrollEnd = true,
    )
}
