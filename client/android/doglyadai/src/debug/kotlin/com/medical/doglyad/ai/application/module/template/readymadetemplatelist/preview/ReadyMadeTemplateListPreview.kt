package com.medical.doglyad.ai.module.readymadetemplatelist

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DPreviewFocusModifier
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Preview(
    name =
        "01 ReadyMadeTemplateListLoadingState LoadingCatalog",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ReadyMadeTemplateListPreview01() {
    ReadyMadeTemplateListPreviewView(
        ReadyMadeTemplateListLoadingState(),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "02 ReadyMadeTemplateListLoadingState LoadingCatalog ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ReadyMadeTemplateListPreview02() {
    ReadyMadeTemplateListPreviewView(
        ReadyMadeTemplateListLoadingState(),
        isScrollEnd = true,
    )
}

@Preview(
    name =
        "03 ReadyMadeTemplateListErrorState CatalogRequestFailed",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ReadyMadeTemplateListPreview03() {
    ReadyMadeTemplateListPreviewView(
        ReadyMadeTemplateListErrorState(
            java.io.IOException(
                "Offline preview",
            ),
        ),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "04 ReadyMadeTemplateListSuccessState EmptyCatalog",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ReadyMadeTemplateListPreview04() {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    ReadyMadeTemplateListPreviewView(
        ReadyMadeTemplateListSuccessState(
            emptyList(),
        ),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "05 ReadyMadeTemplateListSuccessState AvailableTemplates",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ReadyMadeTemplateListPreview05() {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    ReadyMadeTemplateListPreviewView(
        ReadyMadeTemplateListSuccessState(
            factory.readyMadeTemplates,
        ),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "06 ReadyMadeTemplateListSuccessState AvailableTemplates ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ReadyMadeTemplateListPreview06() {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    ReadyMadeTemplateListPreviewView(
        ReadyMadeTemplateListSuccessState(
            factory.readyMadeTemplates,
        ),
        isScrollEnd = true,
    )
}

@Preview(
    name =
        "07 ReadyMadeTemplateListSuccessState FocusedSearch",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ReadyMadeTemplateListPreview07() {
    DPreviewFocusModifier(
        ReadyMadeTemplateListFocus.search,
    ) {
        val context = LocalContext.current
        val factory = remember {
            ModulePreviewFactory(
                context,
            )
        }
        ReadyMadeTemplateListPreviewView(
            ReadyMadeTemplateListSuccessState(
                factory.readyMadeTemplates,
            ),
            isScrollEnd = false,
        )
    }
}
