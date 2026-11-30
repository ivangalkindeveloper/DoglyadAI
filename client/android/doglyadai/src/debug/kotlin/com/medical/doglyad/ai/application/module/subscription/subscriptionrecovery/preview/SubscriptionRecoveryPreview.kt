package com.medical.doglyad.ai.module.subscriptionrecovery

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.ui.DPreviewFocusModifier

@Preview(
    name =
        "01 SubscriptionRecoveryInitialState EnterRecoveryKey",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SubscriptionRecoveryPreview01() =
    SubscriptionRecoveryPreviewView(
        SubscriptionRecoveryInitialState(),
        isScrollEnd = false,
    )

@Preview(
    name =
        "02 SubscriptionRecoveryInitialState EnterRecoveryKey ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SubscriptionRecoveryPreview02() =
    SubscriptionRecoveryPreviewView(
        SubscriptionRecoveryInitialState(),
        isScrollEnd = true,
    )

@Preview(
    name = "03 SubscriptionRecoveryInitialState FocusedKey",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SubscriptionRecoveryPreview03() {
    DPreviewFocusModifier(
        SubscriptionRecoveryFocus.key,
    ) {
        SubscriptionRecoveryPreviewView(
            SubscriptionRecoveryInitialState(),
            isScrollEnd = false,
        )
    }
}

@Preview(
    name =
        "04 SubscriptionRecoveryRestoreLoadingState RestoringAccess",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SubscriptionRecoveryPreview04() =
    SubscriptionRecoveryPreviewView(
        SubscriptionRecoveryRestoreLoadingState(),
        isScrollEnd = false,
    )

@Preview(
    name =
        "05 SubscriptionRecoveryRestoreLoadingState RestoringAccess ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SubscriptionRecoveryPreview05() =
    SubscriptionRecoveryPreviewView(
        SubscriptionRecoveryRestoreLoadingState(),
        isScrollEnd = true,
    )

@Preview(
    name =
        "06 SubscriptionRecoveryInitialState InvalidKeyRetained",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SubscriptionRecoveryPreview06() =
    SubscriptionRecoveryPreviewView(
        SubscriptionRecoveryInitialState(),
        isErrorPresented = true,
        input = "DEMO-KEY",
        isScrollEnd = false,
    )

@Preview(
    name =
        "07 SubscriptionRecoveryInitialState InvalidKeyRetained ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SubscriptionRecoveryPreview07() =
    SubscriptionRecoveryPreviewView(
        SubscriptionRecoveryInitialState(),
        isErrorPresented = true,
        input = "DEMO-KEY",
        isScrollEnd = true,
    )

@Preview(
    name =
        "08 SubscriptionRecoveryInitialState NoActiveSubscription",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SubscriptionRecoveryPreview08() =
    SubscriptionRecoveryPreviewView(
        SubscriptionRecoveryInitialState(),
        isNoActivePresented = true,
        input = "INACTIVE-DEMO-KEY",
        isScrollEnd = false,
    )

@Preview(
    name =
        "09 SubscriptionRecoveryInitialState NoActiveSubscription ScrollEnd",
    locale = "ru",
    widthDp = 393,
    heightDp = 852,
)
@Composable
fun SubscriptionRecoveryPreview09() =
    SubscriptionRecoveryPreviewView(
        SubscriptionRecoveryInitialState(),
        isNoActivePresented = true,
        input = "INACTIVE-DEMO-KEY",
        isScrollEnd = true,
    )
