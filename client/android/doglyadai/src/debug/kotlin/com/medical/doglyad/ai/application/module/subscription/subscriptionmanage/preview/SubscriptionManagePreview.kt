package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.utility.mock.SubscriptionManagePreviewFactory

@Preview(
    name =
        "01 SubscriptionManageCatalogLoadingState LoadingCatalog",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview01() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario.loading,
        isScrollEnd = false,
    )

@Preview(
    name =
        "02 SubscriptionManageCatalogLoadingState LoadingCatalog ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview02() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario.loading,
        isScrollEnd = true,
    )

@Preview(
    name =
        "03 SubscriptionManageErrorState CatalogRequestFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview03() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario.failed,
        isScrollEnd = false,
    )

@Preview(
    name =
        "04 SubscriptionManageInactiveState NoSubscription",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview04() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario.inactive,
        isScrollEnd = false,
    )

@Preview(
    name =
        "05 SubscriptionManageInactiveState NoSubscription ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview05() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario.inactive,
        isScrollEnd = true,
    )

@Preview(
    name = "06 SubscriptionManageActiveState AppleBase",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview06() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario.appleBase,
        isScrollEnd = false,
    )

@Preview(
    name =
        "07 SubscriptionManageActiveState AppleBase ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview07() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario.appleBase,
        isScrollEnd = true,
    )

@Preview(
    name = "08 SubscriptionManageActiveState RobokassaBase",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview08() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario
            .robokassaBase,
        isScrollEnd = false,
    )

@Preview(
    name =
        "09 SubscriptionManageActiveState RobokassaBase ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview09() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario
            .robokassaBase,
        isScrollEnd = true,
    )

@Preview(
    name = "10 SubscriptionManageActiveState ApplePro",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview10() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario.applePro,
        isScrollEnd = false,
    )

@Preview(
    name =
        "11 SubscriptionManageActiveState ApplePro ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview11() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario.applePro,
        isScrollEnd = true,
    )

@Preview(
    name = "12 SubscriptionManageActiveState RobokassaPro",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview12() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario
            .robokassaPro,
        isScrollEnd = false,
    )

@Preview(
    name =
        "13 SubscriptionManageActiveState RobokassaPro ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview13() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario
            .robokassaPro,
        isScrollEnd = true,
    )

@Preview(
    name =
        "14 SubscriptionManageActiveState AppleRenewalDisabled",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview14() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario
            .appleRenewalOff,
        isScrollEnd = false,
    )

@Preview(
    name =
        "15 SubscriptionManageActiveState AppleRenewalDisabled ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview15() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario
            .appleRenewalOff,
        isScrollEnd = true,
    )

@Preview(
    name =
        "16 SubscriptionManageActiveState RobokassaRenewalDisabled",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview16() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario.renewalOff,
        isScrollEnd = false,
    )

@Preview(
    name =
        "17 SubscriptionManageActiveState RobokassaRenewalDisabled ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview17() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario.renewalOff,
        isScrollEnd = true,
    )

@Preview(
    name =
        "18 SubscriptionManageActiveState AutoRenewalDisabledSuccess",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview18() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario
            .autoRenewalDisabledSuccess,
        isScrollEnd = false,
    )

@Preview(
    name =
        "19 SubscriptionManageActiveState AutoRenewalDisabledSuccess ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview19() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario
            .autoRenewalDisabledSuccess,
        isScrollEnd = true,
    )

@Preview(
    name =
        "20 SubscriptionManageActiveState AccessRecoveredSuccess",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview20() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario
            .recoveredAccess,
        isScrollEnd = false,
    )

@Preview(
    name =
        "21 SubscriptionManageActiveState AccessRecoveredSuccess ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview21() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario
            .recoveredAccess,
        isScrollEnd = true,
    )

@Preview(
    name =
        "22 SubscriptionManageActiveState PurchaseCompletedSuccess",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview22() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario
            .purchaseCompletedSuccess,
        isScrollEnd = false,
    )

@Preview(
    name =
        "23 SubscriptionManageActiveState PurchaseCompletedSuccess ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun SubscriptionManagePreview23() =
    SubscriptionManagePreviewView(
        SubscriptionManagePreviewFactory.Scenario
            .purchaseCompletedSuccess,
        isScrollEnd = true,
    )
