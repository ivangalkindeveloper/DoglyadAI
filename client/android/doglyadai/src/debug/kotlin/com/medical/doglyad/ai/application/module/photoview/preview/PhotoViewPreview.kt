package com.medical.doglyad.ai.module.photoview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "01 PhotoViewInitialState LandscapePhoto",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PhotoViewPreview01() = PhotoViewPreviewView()

@Preview(
    name = "02 PhotoViewInitialState ModelRemarks",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PhotoViewPreview02() =
    PhotoViewPreviewView(
        isRemarks = true,
    )

@Preview(
    name = "03 PhotoViewInitialState SavedReportReadOnly",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PhotoViewPreview03() =
    PhotoViewPreviewView(
        isRemarks = true,
        isDeletionAvailable = false,
    )

@Preview(
    name = "04 PhotoViewInitialState PortraitPhoto",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PhotoViewPreview04() =
    PhotoViewPreviewView(
        photos = PhotoViewPreviewFactory.portraitPhotos,
    )

@Preview(
    name = "05 PhotoViewInitialState SquarePhoto",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PhotoViewPreview05() =
    PhotoViewPreviewView(
        photos = PhotoViewPreviewFactory.squarePhotos,
    )
