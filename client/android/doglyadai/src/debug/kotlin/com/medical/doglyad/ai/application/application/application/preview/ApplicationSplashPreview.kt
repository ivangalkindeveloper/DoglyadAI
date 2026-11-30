package com.medical.doglyad.ai.application.root

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.core.initialization.InitializationError
import com.medical.doglyad.ai.ui.DThemeWrapperModifier

@Preview(
    name = "01 ApplicationRootInitialState Splash",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ApplicationSplashPreview01() = DThemeWrapperModifier { ApplicationSplashView() }

@Preview(
    name = "02 ErrorRootOfflineErrorState Offline",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ApplicationSplashPreview02() =
    ApplicationSplashPreviewView(
        InitializationError.noInternetConnection,
    )

@Preview(
    name =
        "03 ApplicationRootLoadingState RetryingInitialization",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ApplicationSplashPreview03() =
    ApplicationSplashPreviewView(
        InitializationError.noInternetConnection,
        true,
    )

@Preview(
    name =
        "04 ErrorRootServiceUnavailableErrorState ServiceUnavailable",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ApplicationSplashPreview04() =
    ApplicationSplashPreviewView(
        InitializationError.serviceUnavailable(
            "support@doglyad.ru",
        ),
    )

@Preview(
    name =
        "05 ErrorRootUnknownErrorState InitializationFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ApplicationSplashPreview05() =
    ApplicationSplashPreviewView(
        InitializationError.ultrasoundExaminationTypesEmpty,
    )
