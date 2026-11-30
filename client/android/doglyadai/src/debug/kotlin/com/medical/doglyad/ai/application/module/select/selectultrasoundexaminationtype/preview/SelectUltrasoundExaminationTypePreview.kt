package com.medical.doglyad.ai.module.selectultrasoundexaminationtype

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name =
        "01 SelectUltrasoundExaminationTypeContentState FirstUse",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectUltrasoundExaminationTypePreview01() =
    SelectUltrasoundExaminationTypePreviewView(
        SelectUltrasoundExaminationTypeContentState(),
        isRecentSectionVisible = false,
        isScrollEnd = false,
    )

@Preview(
    name =
        "02 SelectUltrasoundExaminationTypeContentState FirstUse ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectUltrasoundExaminationTypePreview02() =
    SelectUltrasoundExaminationTypePreviewView(
        SelectUltrasoundExaminationTypeContentState(),
        isRecentSectionVisible = false,
        isScrollEnd = true,
    )

@Preview(
    name =
        "03 SelectUltrasoundExaminationTypeContentState MaximumRecentTypes",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectUltrasoundExaminationTypePreview03() =
    SelectUltrasoundExaminationTypePreviewView(
        SelectUltrasoundExaminationTypeContentState(),
        isRecentSectionVisible = true,
        isScrollEnd = false,
    )

@Preview(
    name =
        "04 SelectUltrasoundExaminationTypeContentState MaximumRecentTypes ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SelectUltrasoundExaminationTypePreview04() =
    SelectUltrasoundExaminationTypePreviewView(
        SelectUltrasoundExaminationTypeContentState(),
        isRecentSectionVisible = true,
        isScrollEnd = true,
    )
