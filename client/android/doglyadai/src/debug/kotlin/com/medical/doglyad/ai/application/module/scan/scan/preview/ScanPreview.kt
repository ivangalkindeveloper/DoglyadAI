package com.medical.doglyad.ai.module.scan

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.DPreviewFocusModifier

@Preview(
    name = "01 ScanInitialState BeforeDraftRestoration",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview01() {
    ScanPreviewView(
        ScanInitialState(),
        isDraftPresent = false,
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "02 ScanInitialState BeforeDraftRestoration ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview02() {
    ScanPreviewView(
        ScanInitialState(),
        isDraftPresent = false,
        isScrollEnd = true,
    )
}

@Preview(
    name = "03 ScanInitializationErrorState DraftReadFailed",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview03() {
    ScanPreviewView(
        ScanInitializationErrorState(
            java.io.IOException(
                "Preview error",
            ),
        ),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "04 ScanInitializationErrorState DraftReadFailed ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview04() {
    ScanPreviewView(
        ScanInitializationErrorState(
            java.io.IOException(
                "Preview error",
            ),
        ),
        isScrollEnd = true,
    )
}

@Preview(
    name = "05 ScanInitialState RestoredDraft",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview05() {
    ScanPreviewView(
        ScanInitialState(),
        isScrollEnd = false,
    )
}

@Preview(
    name = "06 ScanInitialState RestoredDraft ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview06() {
    ScanPreviewView(
        ScanInitialState(),
        isScrollEnd = true,
    )
}

@Preview(
    name = "07 ScanInitialState FocusedExaminationNumber",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview07() {
    DPreviewFocusModifier(
        ScanFocus.examinationNumber,
    ) {
        ScanPreviewView(
            ScanInitialState(),
            isScrollEnd = false,
        )
    }
}

@Preview(
    name = "08 ScanInitialState FocusedPatientName",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview08() {
    DPreviewFocusModifier(
        ScanFocus.patientName,
    ) {
        ScanPreviewView(
            ScanInitialState(),
            isScrollEnd = false,
        )
    }
}

@Preview(
    name = "09 ScanInitialState FocusedPatientHeightCM",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview09() {
    DPreviewFocusModifier(
        ScanFocus.patientHeightCM,
    ) {
        ScanPreviewView(
            ScanInitialState(),
            isScrollEnd = false,
        )
    }
}

@Preview(
    name = "10 ScanInitialState FocusedPatientWeightKG",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview10() {
    DPreviewFocusModifier(
        ScanFocus.patientWeightKG,
    ) {
        ScanPreviewView(
            ScanInitialState(),
            isScrollEnd = false,
        )
    }
}

@Preview(
    name = "11 ScanInitialState FocusedPatientComplaints",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview11() {
    DPreviewFocusModifier(
        ScanFocus.patientComplaints,
    ) {
        ScanPreviewView(
            ScanInitialState(),
            isScrollEnd = false,
        )
    }
}

@Preview(
    name =
        "12 ScanInitialState FocusedExaminationDescription",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview12() {
    DPreviewFocusModifier(
        ScanFocus.examinationDescription,
    ) {
        ScanPreviewView(
            ScanInitialState(),
            isScrollEnd = false,
        )
    }
}

@Preview(
    name = "13 ScanInitialState PatientNotPrepared",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview13() {
    ScanPreviewView(
        ScanInitialState(),
        isPatientPreparedForExamination = false,
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "14 ScanInitialState PatientNotPrepared ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview14() {
    ScanPreviewView(
        ScanInitialState(),
        isPatientPreparedForExamination = false,
        isScrollEnd = true,
    )
}

@Preview(
    name = "15 ScanGenerationLoadingState GeneratingReport",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview15() {
    ScanPreviewView(
        ScanGenerationLoadingState(
            UltrasoundExaminationDraftForm(
                "PREVIEW-001",
                "Тестовый пациент",
                PatientGender.female,
                "1990-01-01",
                "168",
                "62",
                "Нет",
                com.medical.doglyad.ai.utility.mock.UltrasoundExaminationReportPreviewFactory
                    .description,
                true,
            ),
        ),
        isScrollEnd = false,
    )
}

@Preview(
    name =
        "16 ScanGenerationLoadingState GeneratingReport ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview16() {
    ScanPreviewView(
        ScanGenerationLoadingState(
            UltrasoundExaminationDraftForm(
                "PREVIEW-001",
                "Тестовый пациент",
                PatientGender.female,
                "1990-01-01",
                "168",
                "62",
                "Нет",
                com.medical.doglyad.ai.utility.mock.UltrasoundExaminationReportPreviewFactory
                    .description,
                true,
            ),
        ),
        isScrollEnd = true,
    )
}

@Preview(
    name = "17 ScanErrorState GenerationFailed",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview17() {
    ScanPreviewView(
        ScanErrorState(
            java.io.IOException(
                "Preview error",
            ),
        ),
        isScrollEnd = false,
    )
}

@Preview(
    name = "18 ScanErrorState GenerationFailed ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun ScanPreview18() {
    ScanPreviewView(
        ScanErrorState(
            java.io.IOException(
                "Preview error",
            ),
        ),
        isScrollEnd = true,
    )
}
