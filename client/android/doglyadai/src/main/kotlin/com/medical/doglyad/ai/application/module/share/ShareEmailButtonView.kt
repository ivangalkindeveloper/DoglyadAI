package com.medical.doglyad.ai.module.share

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.modifier.PaidBadgeModifier

@Composable
fun ShareEmailButtonView(
    isProcessing: Boolean,
) {
    val viewModel = LocalShareViewModel.current
    val context = LocalContext.current
    val availability =
        viewModel.subscriptionAvailability(
            SubscriptionPaidFeature.sendingReportByEmail,
        )
    val isVisible =
        when (availability) {
            SubscriptionFeatureAvailability.available,
            SubscriptionFeatureAvailability.offered -> true
            SubscriptionFeatureAvailability.unavailable -> false
        }
    DAnimatedVisibility(
        isVisible,
        viewModel.animation,
    ) {
        PaidBadgeModifier(
            availability,
        ) {
            DListButton(
                com.medical.doglyad.ai.ui.R.drawable.mail,
                viewModel.l10n[L10NKey.buttonShareEmail],
                {
                    viewModel.onTapEmail(
                        context,
                    )
                },
                isDisabled = isProcessing,
                accessibilityIdentifier = "share.email",
            )
        }
    }
}
