package com.medical.doglyad.ai.module.history

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.core.LocalDependencyContainer
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import com.medical.doglyad.ai.utility.mock.HistoryPreviewFactory
import com.medical.doglyad.ai.utility.mock.UltrasoundExaminationReportPreviewFactory

@Preview(
    name = "01 HistoryErrorState ReportsReadFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun HistoryPreview01() =
    HistoryPreviewView(
        HistoryPreviewFactory.Scenario.failed,
        isScrollEnd = false,
    )

@Preview(
    name = "02 HistoryEmptyState NoReports",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun HistoryPreview02() =
    HistoryPreviewView(
        HistoryPreviewFactory.Scenario.empty,
        isScrollEnd = false,
    )

@Preview(
    name = "03 HistoryEmptyState NoReports ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun HistoryPreview03() =
    HistoryPreviewView(
        HistoryPreviewFactory.Scenario.empty,
        isScrollEnd = true,
    )

@Preview(
    name = "04 HistoryContentState SingleReport",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun HistoryPreview04() =
    HistoryPreviewView(
        HistoryPreviewFactory.Scenario.singleReport,
        isScrollEnd = false,
    )

@Preview(
    name = "05 HistoryContentState SingleReport ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun HistoryPreview05() =
    HistoryPreviewView(
        HistoryPreviewFactory.Scenario.singleReport,
        isScrollEnd = true,
    )

@Preview(
    name = "06 HistoryContentState GroupedReports",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun HistoryPreview06() =
    HistoryPreviewView(
        HistoryPreviewFactory.Scenario.groupedReports,
        isScrollEnd = false,
    )

@Preview(
    name = "07 HistoryContentState GroupedReports ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun HistoryPreview07() =
    HistoryPreviewView(
        HistoryPreviewFactory.Scenario.groupedReports,
        isScrollEnd = true,
    )

@Preview(
    name = "08 HistoryErrorState NextPageReadFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun HistoryPreview08() =
    HistoryPreviewView(
        HistoryPreviewFactory.Scenario.nextPageFailed,
        isScrollEnd = false,
    )

@Preview(
    name =
        "09 HistoryErrorState NextPageReadFailed ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun HistoryPreview09() =
    HistoryPreviewView(
        HistoryPreviewFactory.Scenario.nextPageFailed,
        isScrollEnd = true,
    )

@Preview(
    name = "10 HistoryCardView ReportCard",
    locale = "ru",
)
@Composable
fun HistoryPreview10() {
    val context = LocalContext.current
    val factory = remember {
        HistoryPreviewFactory(
            context,
        )
    }
    val report = remember { UltrasoundExaminationReportPreviewFactory.makeReport() }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDependencyContainer provides
                factory.makeContainer(),
        ) {
            HistoryCardView(
                report,
            ) {}
        }
    }
}
