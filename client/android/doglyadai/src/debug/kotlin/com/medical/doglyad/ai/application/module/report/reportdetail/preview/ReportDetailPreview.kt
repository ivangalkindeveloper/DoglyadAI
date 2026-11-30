package com.medical.doglyad.ai.module.reportdetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "01 ReportDetailContentState SavedReport",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportDetailPreview01() =
    ReportDetailPreviewView(
        ReportDetailContentState(),
        isScrollEnd = false,
    )

@Preview(
    name =
        "02 ReportDetailContentState SavedReport ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportDetailPreview02() =
    ReportDetailPreviewView(
        ReportDetailContentState(),
        isScrollEnd = true,
    )

@Preview(
    name =
        "03 ReportDetailGenerationLoadingState RegeneratingReport",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportDetailPreview03() =
    ReportDetailPreviewView(
        ReportDetailGenerationLoadingState(),
        isScrollEnd = false,
    )

@Preview(
    name =
        "04 ReportDetailGenerationLoadingState RegeneratingReport ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportDetailPreview04() =
    ReportDetailPreviewView(
        ReportDetailGenerationLoadingState(),
        isScrollEnd = true,
    )

@Preview(
    name = "05 ReportDetailErrorState ReportOperationFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportDetailPreview05() =
    ReportDetailPreviewView(
        ReportDetailErrorState(
            java.io.IOException(
                "Offline preview",
            ),
        ),
        isScrollEnd = false,
    )

@Preview(
    name =
        "06 ReportDetailErrorState ReportOperationFailed ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportDetailPreview06() =
    ReportDetailPreviewView(
        ReportDetailErrorState(
            java.io.IOException(
                "Offline preview",
            ),
        ),
        isScrollEnd = true,
    )
