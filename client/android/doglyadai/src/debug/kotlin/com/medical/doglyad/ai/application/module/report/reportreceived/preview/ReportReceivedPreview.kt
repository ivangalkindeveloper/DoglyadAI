package com.medical.doglyad.ai.module.reportreceived

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.utility.mock.ReportReceivedPreviewFactory

@Preview(
    name =
        "01 ReportReceivedContentState WaitingForFirstToken",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview01() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .waitingForFirstToken,
        isScrollEnd = false,
    )

@Preview(
    name =
        "02 ReportReceivedContentState WaitingForFirstToken ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview02() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .waitingForFirstToken,
        isScrollEnd = true,
    )

@Preview(
    name = "03 ReportReceivedContentState FirstToken",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview03() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.firstToken,
        isScrollEnd = false,
    )

@Preview(
    name =
        "04 ReportReceivedContentState FirstToken ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview04() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.firstToken,
        isScrollEnd = true,
    )

@Preview(
    name =
        "05 ReportReceivedContentState StreamingDescription",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview05() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .streamingDescription,
        isScrollEnd = false,
    )

@Preview(
    name =
        "06 ReportReceivedContentState StreamingDescription ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview06() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .streamingDescription,
        isScrollEnd = true,
    )

@Preview(
    name =
        "07 ReportReceivedContentState StreamingConclusion",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview07() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .streamingConclusion,
        isScrollEnd = false,
    )

@Preview(
    name =
        "08 ReportReceivedContentState StreamingConclusion ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview08() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .streamingConclusion,
        isScrollEnd = true,
    )

@Preview(
    name = "09 ReportReceivedContentState CompletedReport",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview09() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.completed,
        isScrollEnd = false,
    )

@Preview(
    name =
        "10 ReportReceivedContentState CompletedReport ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview10() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.completed,
        isScrollEnd = true,
    )

@Preview(
    name =
        "11 ReportReceivedContentState CompletedWithRemarks",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview11() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .completedWithRemarks,
        isScrollEnd = false,
    )

@Preview(
    name =
        "12 ReportReceivedContentState CompletedWithRemarks ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview12() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .completedWithRemarks,
        isScrollEnd = true,
    )

@Preview(
    name =
        "13 ReportReceivedContentState OpenedFromReportDetail",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview13() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .fromReportDetail,
        isScrollEnd = false,
    )

@Preview(
    name =
        "14 ReportReceivedContentState OpenedFromReportDetail ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview14() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .fromReportDetail,
        isScrollEnd = true,
    )

@Preview(
    name = "15 ReportReceivedContentState NoWorkEmail",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview15() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.withoutEmail,
        isScrollEnd = false,
    )

@Preview(
    name =
        "16 ReportReceivedContentState NoWorkEmail ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview16() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.withoutEmail,
        isScrollEnd = true,
    )

@Preview(
    name = "17 ReportReceivedContentState EmailRequiresPro",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview17() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.emailOffered,
        isScrollEnd = false,
    )

@Preview(
    name =
        "18 ReportReceivedContentState EmailRequiresPro ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview18() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.emailOffered,
        isScrollEnd = true,
    )

@Preview(
    name = "19 ReportReceivedContentState EmailUnavailable",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview19() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .emailUnavailable,
        isScrollEnd = false,
    )

@Preview(
    name =
        "20 ReportReceivedContentState EmailUnavailable ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview20() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .emailUnavailable,
        isScrollEnd = true,
    )

@Preview(
    name = "21 ReportReceivedLoadingState SendingEmail",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview21() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.sendingEmail,
        isScrollEnd = false,
    )

@Preview(
    name =
        "22 ReportReceivedLoadingState SendingEmail ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview22() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.sendingEmail,
        isScrollEnd = true,
    )

@Preview(
    name =
        "23 ReportReceivedDeliveryErrorState EmailDeliveryFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview23() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.deliveryFailed,
        isScrollEnd = false,
    )

@Preview(
    name =
        "24 ReportReceivedDeliveryErrorState EmailDeliveryFailed ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview24() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.deliveryFailed,
        isScrollEnd = true,
    )

@Preview(
    name =
        "25 ReportReceivedContentState InterruptedWithoutText",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview25() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .interruptedWithoutText,
        isScrollEnd = false,
    )

@Preview(
    name =
        "26 ReportReceivedContentState InterruptedWithoutText ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview26() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .interruptedWithoutText,
        isScrollEnd = true,
    )

@Preview(
    name =
        "27 ReportReceivedContentState InterruptedWithPartialText",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview27() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.interrupted,
        isScrollEnd = false,
    )

@Preview(
    name =
        "28 ReportReceivedContentState InterruptedWithPartialText ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview28() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.interrupted,
        isScrollEnd = true,
    )

@Preview(
    name =
        "29 ReportReceivedContentState GenerationFailedWithoutText",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview29() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .failedWithoutText,
        isScrollEnd = false,
    )

@Preview(
    name =
        "30 ReportReceivedContentState GenerationFailedWithoutText ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview30() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario
            .failedWithoutText,
        isScrollEnd = true,
    )

@Preview(
    name =
        "31 ReportReceivedContentState GenerationFailedWithPartialText",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview31() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.failed,
        isScrollEnd = false,
    )

@Preview(
    name =
        "32 ReportReceivedContentState GenerationFailedWithPartialText ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview32() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.failed,
        isScrollEnd = true,
    )

@Preview(
    name =
        "33 ReportReceivedContentState GenerationCancelled",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview33() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.cancelled,
        isScrollEnd = false,
    )

@Preview(
    name =
        "34 ReportReceivedContentState GenerationCancelled ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ReportReceivedPreview34() =
    ReportReceivedPreviewView(
        ReportReceivedPreviewFactory.Scenario.cancelled,
        isScrollEnd = true,
    )
