package com.medical.doglyad.ai.module.settingsai

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.domain.TranscriberType
import com.medical.doglyad.ai.ui.DPreviewFocusModifier

@Preview(
    name = "01 SettingsAIInitialState CurrentPreferences",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SettingsAIPreview01() {
    SettingsAIPreviewView(
        SettingsAIInitialState(),
    )
}

@Preview(
    name =
        "02 SettingsAIInitialState CurrentPreferences ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SettingsAIPreview02() {
    SettingsAIPreviewView(
        SettingsAIInitialState(),
        isScrollEnd = true,
    )
}

@Preview(
    name = "03 SettingsAIInitialState FocusedTemperature",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SettingsAIPreview03() {
    DPreviewFocusModifier(
        SettingsAIFocus.temperature,
    ) {
        SettingsAIPreviewView(
            SettingsAIInitialState(),
        )
    }
}

@Preview(
    name = "04 SettingsAIInitialState FocusedLength",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SettingsAIPreview04() {
    DPreviewFocusModifier(
        SettingsAIFocus.length,
    ) {
        SettingsAIPreviewView(
            SettingsAIInitialState(),
        )
    }
}

@Preview(
    name = "05 SettingsAIInitialState TOneServerParsing",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SettingsAIPreview05() {
    SettingsAIPreviewView(
        SettingsAIInitialState(),
        transcriberType = TranscriberType.tOne,
    )
}

@Preview(
    name =
        "06 SettingsAIInitialState TOneServerParsing ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SettingsAIPreview06() {
    SettingsAIPreviewView(
        SettingsAIInitialState(),
        transcriberType = TranscriberType.tOne,
        isScrollEnd = true,
    )
}

@Preview(
    name = "07 SettingsAIErrorState PreferencesSaveFailed",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SettingsAIPreview07() {
    SettingsAIPreviewView(
        SettingsAIErrorState(
            java.io.IOException(
                "Preview",
            ),
        ),
    )
}

@Preview(
    name =
        "08 SettingsAIErrorState PreferencesSaveFailed ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SettingsAIPreview08() {
    SettingsAIPreviewView(
        SettingsAIErrorState(
            java.io.IOException(
                "Preview",
            ),
        ),
        isScrollEnd = true,
    )
}
