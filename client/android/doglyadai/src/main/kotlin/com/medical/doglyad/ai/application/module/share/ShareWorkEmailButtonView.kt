package com.medical.doglyad.ai.module.share

import androidx.compose.runtime.Composable
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.modifier.PaidBadgeModifier

@Composable
fun ShareWorkEmailButtonView(
    isProcessing: Boolean,
) {
    val viewModel = LocalShareViewModel.current
    val availability =
        viewModel.subscriptionAvailability(
            SubscriptionPaidFeature.sendingReportByEmail,
        )
    val isAvailable =
        when (availability) {
            SubscriptionFeatureAvailability.available,
            SubscriptionFeatureAvailability.offered -> true
            SubscriptionFeatureAvailability.unavailable -> false
        }
    DAnimatedVisibility(
        viewModel.userEmail != null && isAvailable,
        viewModel.animation,
    ) {
        PaidBadgeModifier(
            availability,
        ) {
            DListButton(
                com.medical.doglyad.ai.ui.R.drawable.send,
                viewModel.userEmailButtonTitle,
                viewModel::onTapUserEmail,
                isLoading = isProcessing,
                accessibilityIdentifier = "share.workEmail",
            )
        }
    }
}
