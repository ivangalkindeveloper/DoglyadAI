package com.medical.doglyad.ai.module.scanspeech

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.speech.*
import com.medical.doglyad.ai.ui.DPreviewFocusModifier
import com.medical.doglyad.ai.utility.mock.*

@Preview(
    name = "01 ScanSpeechModelLoadingState CheckingModel",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview01() {
    ScanSpeechPreviewView(
        ScanSpeechModelLoadingState(
            DSpeechModelPreparationStatus.Checking,
        ),
    )
}

@Preview(
    name =
        "02 ScanSpeechModelLoadingState DownloadingWithoutProgress",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview02() {
    ScanSpeechPreviewView(
        ScanSpeechModelLoadingState(
            DSpeechModelPreparationStatus.Downloading(
                null,
            ),
        ),
    )
}

@Preview(
    name =
        "03 ScanSpeechModelLoadingState DownloadingWithProgress",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview03() {
    ScanSpeechPreviewView(
        ScanSpeechModelLoadingState(
            DSpeechModelPreparationStatus.Downloading(
                .45,
            ),
        ),
    )
}

@Preview(
    name =
        "04 ScanSpeechModelLoadingState LoadingModelIntoMemory",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview04() {
    ScanSpeechPreviewView(
        ScanSpeechModelLoadingState(
            DSpeechModelPreparationStatus.Loading,
        ),
    )
}

@Preview(
    name =
        "05 ScanSpeechModelPreparationErrorState ModelPreparationFailed",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview05() {
    ScanSpeechPreviewView(
        ScanSpeechModelPreparationErrorState(),
    )
}

@Preview(
    name = "06 ScanSpeechReadyState ReadyToRecord",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview06() {
    ScanSpeechPreviewView(
        ScanSpeechReadyState(),
    )
}

@Preview(
    name =
        "07 ScanSpeechRecordingPreparationLoadingState PreparingRecording",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview07() {
    ScanSpeechPreviewView(
        ScanSpeechRecordingPreparationLoadingState(),
    )
}

@Preview(
    name = "08 ScanSpeechRecordingState RecordingSpeech",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview08() {
    ScanSpeechPreviewView(
        ScanSpeechRecordingState(),
    )
}

@Preview(
    name =
        "09 ScanSpeechTranscriptionLoadingState TranscribingSpeech",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview09() {
    ScanSpeechPreviewView(
        ScanSpeechTranscriptionLoadingState(),
    )
}

@Preview(
    name =
        "10 ScanSpeechTranscriptionErrorState RecordingRetained",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview10() {
    ScanSpeechPreviewView(
        ScanSpeechTranscriptionErrorState(),
    )
}

@Preview(
    name =
        "11 ScanSpeechReviewTranscriptState TranscriptReview",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview11() {
    ScanSpeechPreviewView(
        ScanSpeechReviewTranscriptState(),
    )
}

@Preview(
    name =
        "12 ScanSpeechReviewTranscriptState TranscriptReview ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview12() {
    ScanSpeechPreviewView(
        ScanSpeechReviewTranscriptState(),
        isScrollEnd = true,
    )
}

@Preview(
    name =
        "13 ScanSpeechReviewTranscriptState FocusedTranscript",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview13() {
    DPreviewFocusModifier(
        true,
    ) {
        ScanSpeechPreviewView(
            ScanSpeechReviewTranscriptState(),
        )
    }
}

@Preview(
    name =
        "14 ScanSpeechReviewParsingLoadingState ParsingReviewedTranscript",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview14() {
    ScanSpeechPreviewView(
        ScanSpeechReviewParsingLoadingState(
            UltrasoundExaminationReportPreviewFactory
                .description,
        ),
    )
}

@Preview(
    name =
        "15 ScanSpeechReviewParsingLoadingState ParsingReviewedTranscript ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview15() {
    ScanSpeechPreviewView(
        ScanSpeechReviewParsingLoadingState(
            UltrasoundExaminationReportPreviewFactory
                .description,
        ),
        isScrollEnd = true,
    )
}

@Preview(
    name = "16 ScanSpeechReviewProposalState MultipleFields",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview16() {
    ScanSpeechPreviewView(
        ScanSpeechProposalPreviewFixture(
                ScanSpeechProposalPreviewFixture.Scenario
                    .multipleFields,
            )
            .state,
    )
}

@Preview(
    name =
        "17 ScanSpeechReviewProposalState MultipleFields ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview17() {
    ScanSpeechPreviewView(
        ScanSpeechProposalPreviewFixture(
                ScanSpeechProposalPreviewFixture.Scenario
                    .multipleFields,
            )
            .state,
        isScrollEnd = true,
    )
}

@Preview(
    name =
        "18 ScanSpeechReviewProposalState PatientNotPrepared",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview18() {
    ScanSpeechPreviewView(
        ScanSpeechProposalPreviewFixture(
                ScanSpeechProposalPreviewFixture.Scenario
                    .patientNotPrepared,
            )
            .state,
    )
}

@Preview(
    name =
        "19 ScanSpeechReviewProposalState PatientNotPrepared ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanSpeechPreview19() {
    ScanSpeechPreviewView(
        ScanSpeechProposalPreviewFixture(
                ScanSpeechProposalPreviewFixture.Scenario
                    .patientNotPrepared,
            )
            .state,
        isScrollEnd = true,
    )
}
