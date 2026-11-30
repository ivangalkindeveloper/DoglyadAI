package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.utility.mock.SubscriptionPaywallPreviewFactory

@Preview(
    name =
        "01 SubscriptionPaywallCatalogLoadingState LoadingPlans",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview01() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario.loading,
        isScrollEnd = false,
    )

@Preview(
    name =
        "02 SubscriptionPaywallCatalogLoadingState LoadingPlans ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview02() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario.loading,
        isScrollEnd = true,
    )

@Preview(
    name =
        "03 SubscriptionPaywallCatalogErrorState PlansRequestFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview03() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario.failed,
        isScrollEnd = false,
    )

@Preview(
    name =
        "04 SubscriptionPaywallSuccessState AvailablePlans",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview04() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario.available,
        isScrollEnd = false,
    )

@Preview(
    name =
        "05 SubscriptionPaywallSuccessState AvailablePlans ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview05() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario.available,
        isScrollEnd = true,
    )

@Preview(
    name =
        "06 SubscriptionPaywallSuccessState AutoRenewalOff",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview06() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario
            .renewalOff,
        isScrollEnd = false,
    )

@Preview(
    name =
        "07 SubscriptionPaywallSuccessState AutoRenewalOff ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview07() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario
            .renewalOff,
        isScrollEnd = true,
    )

@Preview(
    name =
        "08 SubscriptionPaywallPurchaseLoadingState Purchasing",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview08() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario
            .purchasing,
        isScrollEnd = false,
    )

@Preview(
    name =
        "09 SubscriptionPaywallPurchaseLoadingState Purchasing ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview09() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario
            .purchasing,
        isScrollEnd = true,
    )

@Preview(
    name =
        "10 SubscriptionPaywallOperationErrorState PaymentOperationFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview10() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario
            .operationFailed,
        isScrollEnd = false,
    )

@Preview(
    name =
        "11 SubscriptionPaywallOperationErrorState PaymentOperationFailed ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview11() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario
            .operationFailed,
        isScrollEnd = true,
    )

@Preview(
    name =
        "12 SubscriptionPaywallPaymentPendingState UnconfirmedPayment",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview12() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario.pending,
        isScrollEnd = false,
    )

@Preview(
    name =
        "13 SubscriptionPaywallPaymentPendingState UnconfirmedPayment ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview13() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario.pending,
        isScrollEnd = true,
    )

@Preview(
    name =
        "14 SubscriptionPaywallSuccessState PurchaseCompletedMessage",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview14() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario.completed,
        isScrollEnd = false,
    )

@Preview(
    name =
        "15 SubscriptionPaywallSuccessState PurchaseCompletedMessage ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionPaywallPreview15() =
    SubscriptionPaywallPreviewView(
        SubscriptionPaywallPreviewFactory.Scenario.completed,
        isScrollEnd = true,
    )
