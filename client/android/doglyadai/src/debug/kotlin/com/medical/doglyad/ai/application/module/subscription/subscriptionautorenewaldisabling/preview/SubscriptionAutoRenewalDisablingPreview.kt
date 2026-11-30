package com.medical.doglyad.ai.module.subscriptionautorenewaldisabling

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.domain.*

@Preview(
    name =
        "01 SubscriptionAutoRenewalDisablingInitialState ConfirmDisabling",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionAutoRenewalDisablingPreview01() =
    SubscriptionAutoRenewalDisablingPreviewView(
        SubscriptionAutoRenewalDisablingInitialState(),
    )

@Preview(
    name =
        "02 SubscriptionAutoRenewalDisablingLoadingState Disabling",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionAutoRenewalDisablingPreview02() =
    SubscriptionAutoRenewalDisablingPreviewView(
        SubscriptionAutoRenewalDisablingLoadingState(),
    )
