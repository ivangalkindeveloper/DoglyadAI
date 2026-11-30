package com.medical.doglyad.ai.module.patientconsent

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "01 PatientConsentInitialState RequestConsent",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PatientConsentPreview01() =
    PatientConsentPreviewView(
        PatientConsentInitialState(
            isDoNotAskAgain = false,
        ),
        isErrorPresented = false,
    )

@Preview(
    name =
        "02 PatientConsentInitialState DoNotAskAgainSelected",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PatientConsentPreview02() =
    PatientConsentPreviewView(
        PatientConsentInitialState(
            isDoNotAskAgain = true,
        ),
        isErrorPresented = false,
    )

@Preview(
    name =
        "03 PatientConsentInitialState PreferenceSaveFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PatientConsentPreview03() =
    PatientConsentPreviewView(
        PatientConsentInitialState(
            isDoNotAskAgain = true,
        ),
        isErrorPresented = true,
    )
