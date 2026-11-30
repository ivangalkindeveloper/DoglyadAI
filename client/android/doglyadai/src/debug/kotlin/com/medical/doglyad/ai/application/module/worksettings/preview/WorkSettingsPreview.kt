package com.medical.doglyad.ai.module.worksettings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.ui.DPreviewFocusModifier

@Preview(
    name = "01 WorkSettingsInitialState WorkPreferences",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun WorkSettingsPreview01() =
    WorkSettingsPreviewView(
        WorkSettingsInitialState(),
        isNeedPatientConsent = true,
        isScrollEnd = false,
    )

@Preview(
    name =
        "02 WorkSettingsInitialState WorkPreferences ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun WorkSettingsPreview02() =
    WorkSettingsPreviewView(
        WorkSettingsInitialState(),
        isNeedPatientConsent = true,
        isScrollEnd = true,
    )

@Preview(
    name = "03 WorkSettingsInitialState FocusedEmail",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun WorkSettingsPreview03() {
    DPreviewFocusModifier(
        WorkSettingsFocus.email,
    ) {
        WorkSettingsPreviewView(
            WorkSettingsInitialState(),
            isNeedPatientConsent = true,
            isScrollEnd = false,
        )
    }
}

@Preview(
    name =
        "04 WorkSettingsInitialState PatientConsentDisabled",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun WorkSettingsPreview04() =
    WorkSettingsPreviewView(
        WorkSettingsInitialState(),
        isNeedPatientConsent = false,
        isScrollEnd = false,
    )

@Preview(
    name =
        "05 WorkSettingsInitialState PatientConsentDisabled ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun WorkSettingsPreview05() =
    WorkSettingsPreviewView(
        WorkSettingsInitialState(),
        isNeedPatientConsent = false,
        isScrollEnd = true,
    )

@Preview(
    name = "06 WorkSettingsErrorState PreferencesSaveFailed",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun WorkSettingsPreview06() =
    WorkSettingsPreviewView(
        WorkSettingsErrorState(
            java.io.IOException(
                "Preview",
            ),
        ),
        isNeedPatientConsent = true,
        isScrollEnd = false,
    )

@Preview(
    name =
        "07 WorkSettingsErrorState PreferencesSaveFailed ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun WorkSettingsPreview07() =
    WorkSettingsPreviewView(
        WorkSettingsErrorState(
            java.io.IOException(
                "Preview",
            ),
        ),
        isNeedPatientConsent = true,
        isScrollEnd = true,
    )
