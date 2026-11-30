package com.medical.doglyad.ai.module.share

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.domain.SubscriptionFeatureAvailability

@Preview(
    name = "01 ShareInitialState AvailableActions",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SharePreview01() =
    SharePreviewView(
        ShareInitialState(),
    )

@Preview(
    name = "02 ShareLoadingState PreparingDocument",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SharePreview02() =
    SharePreviewView(
        ShareLoadingState(),
    )

@Preview(
    name = "03 ShareErrorState DocumentPreparationFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SharePreview03() =
    SharePreviewView(
        ShareErrorState(
            java.io.IOException(
                "Offline preview",
            ),
        ),
    )

@Preview(
    name = "04 ShareInitialState NoWorkEmail",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SharePreview04() =
    SharePreviewView(
        ShareInitialState(),
        userEmail = null,
    )

@Preview(
    name = "05 ShareInitialState EmailRequiresPro",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SharePreview05() =
    SharePreviewView(
        ShareInitialState(),
        availability =
            SubscriptionFeatureAvailability.offered,
    )

@Preview(
    name = "06 ShareInitialState EmailUnavailable",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SharePreview06() =
    SharePreviewView(
        ShareInitialState(),
        availability =
            SubscriptionFeatureAvailability.unavailable,
    )
