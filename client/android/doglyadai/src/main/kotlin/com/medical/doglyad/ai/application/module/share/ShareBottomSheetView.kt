package com.medical.doglyad.ai.module.share

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

internal val LocalShareViewModel =
    staticCompositionLocalOf<ShareViewModel> {
        error(
            "Share owner is required",
        )
    }

@Composable
fun ShareBottomSheetView(
    viewModel: ShareViewModel,
) {
    val availability =
        viewModel.subscriptionAvailability(
            SubscriptionPaidFeature.sendingReportByEmail,
        )
    val fraction =
        when (availability) {
            SubscriptionFeatureAvailability.available,
            SubscriptionFeatureAvailability.offered -> if (viewModel.userEmail != null) .4 else .3
            SubscriptionFeatureAvailability.unavailable -> .3
        }
    CompositionLocalProvider(
        LocalShareViewModel provides viewModel,
        LocalL10N provides viewModel.l10n,
    ) {
        DBottomSheet(
            title = viewModel.l10n[L10NKey.shareTitle],
            fraction = fraction,
            onDismiss = viewModel::onTapBack,
            content = { toolbarHeight, _ ->
                ShareActionsView(
                    toolbarHeight,
                )
            },
            accessibilityIdentifier = "share.sheet",
        )
    }
}
