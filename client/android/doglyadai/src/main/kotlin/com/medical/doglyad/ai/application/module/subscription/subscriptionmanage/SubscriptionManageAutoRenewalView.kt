package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionManageAutoRenewalView(
    status: SubscriptionStatus?,
) {
    val viewModel = LocalSubscriptionManageViewModel.current
    when (status?.source) {
        SubscriptionSource.robokassa ->
            if (status.isAutoRenewing)
                DListButtonCard(
                    title =
                        viewModel.l10n[
                                L10NKey
                                    .subscriptionManageDisableAutoRenewalButton],
                    action =
                        viewModel::onTapDisableAutoRenewal,
                    isDisabled = viewModel.isProcessing,
                    accessibilityIdentifier =
                        "subscriptionManage.disableAutoRenewal",
                )
        SubscriptionSource.apple,
        null -> Unit
    }
}
