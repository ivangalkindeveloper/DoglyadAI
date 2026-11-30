package com.medical.doglyad.ai.module.subscriptionchange

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.domain.*

@Preview(
    name = "01 SubscriptionChangeDefaultState Robokassa",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionChangePreview01() =
    SubscriptionChangePreviewView(
        SubscriptionSource.robokassa,
    )

@Preview(
    name = "02 SubscriptionChangeDefaultState Apple",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionChangePreview02() =
    SubscriptionChangePreviewView(
        SubscriptionSource.apple,
    )
