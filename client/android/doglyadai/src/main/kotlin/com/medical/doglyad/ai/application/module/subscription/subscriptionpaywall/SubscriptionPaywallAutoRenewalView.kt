package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallAutoRenewalView(
    state: SubscriptionPaywallContentState,
) {
    val viewModel = LocalSubscriptionPaywallViewModel.current
    when (state.selectedPlan?.source) {
        SubscriptionSource.robokassa ->
            DToggleCard(
                title =
                    viewModel.l10n[
                            L10NKey
                                .subscriptionPaywallAutoRenewalLabel],
                value = state.isAutoRenewing,
                action = viewModel::onToggleAutoRenewal,
                isDisabled = viewModel.isProcessing,
                accessibilityIdentifier =
                    "paywall.autoRenewal",
            )
        SubscriptionSource.apple,
        null -> Unit
    }
}
