package com.medical.doglyad.ai.module.reportreceived

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun ReportReceivedEmailButtonView() {
    val viewModel = LocalReportReceivedViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isSending =
        when (state) {
            is ReportReceivedLoadingState -> true
            else -> false
        }
    val isAvailable =
        when (
            viewModel.subscriptionAvailability(
                SubscriptionPaidFeature.sendingReportByEmail,
            )
        ) {
            SubscriptionFeatureAvailability.available,
            SubscriptionFeatureAvailability.offered -> true
            SubscriptionFeatureAvailability.unavailable -> false
        }
    DAnimatedVisibility(
        viewModel.userEmail != null && isAvailable,
        viewModel.animation,
    ) {
        DButton(
            title = viewModel.userEmailButtonTitle,
            action = viewModel::onTapUserEmail,
            image =
                com.medical.doglyad.ai.ui.R.drawable.send,
            truncatingTitleSuffix = viewModel.userEmail,
            badge = viewModel.userEmailButtonBadge,
            isLoading = isSending,
            style = DButtonStyleType.textWeak,
            accessibilityIdentifier =
                "reportReceived.sendEmail",
        )
    }
}
