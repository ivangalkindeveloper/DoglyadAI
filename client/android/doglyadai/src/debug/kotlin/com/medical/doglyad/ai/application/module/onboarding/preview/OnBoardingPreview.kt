package com.medical.doglyad.ai.module.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "01 OnBoardingInitialState Welcome",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun OnBoardingPreview01() =
    OnBoardingPreviewView(
        OnBoardingInitialState(),
    )

@Preview(
    name = "02 OnBoardingSecondState Features",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun OnBoardingPreview02() =
    OnBoardingPreviewView(
        OnBoardingSecondState(),
    )

@Preview(
    name = "03 OnBoardingLegalState ConsentNotSelected",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun OnBoardingPreview03() =
    OnBoardingPreviewView(
        OnBoardingLegalState(),
    )

@Preview(
    name = "04 OnBoardingLegalState ConsentSelected",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun OnBoardingPreview04() =
    OnBoardingPreviewView(
        OnBoardingLegalState(
            isLegalAccepted = true,
        ),
    )

@Preview(
    name =
        "05 OnBoardingExaminationTypeState ChooseExaminationType",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun OnBoardingPreview05() =
    OnBoardingPreviewView(
        OnBoardingExaminationTypeState(),
    )

@Preview(
    name = "06 OnBoardingFinalState ReadyToStart",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun OnBoardingPreview06() =
    OnBoardingPreviewView(
        OnBoardingFinalState(),
    )

@Preview(
    name = "07 OnBoardingLoadingState SavingPreferences",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun OnBoardingPreview07() =
    OnBoardingPreviewView(
        OnBoardingLoadingState(),
    )

@Preview(
    name = "08 OnBoardingErrorState PreferencesSaveFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun OnBoardingPreview08() =
    OnBoardingPreviewView(
        OnBoardingErrorState(
            java.io.IOException(
                "Preview",
            ),
        ),
    )
