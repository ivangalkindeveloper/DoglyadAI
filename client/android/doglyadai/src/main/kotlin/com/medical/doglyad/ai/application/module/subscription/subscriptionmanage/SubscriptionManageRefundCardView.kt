package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionManageRefundCardView(
    state: SubscriptionManageSuccessState,
) {
    val viewModel = LocalSubscriptionManageViewModel.current
    when (state) {
        is SubscriptionManageActiveState ->
            DListButtonCard(
                title =
                    viewModel.l10n[
                            L10NKey
                                .subscriptionManageRefundButton],
                description = viewModel.refundDescription,
                action = viewModel::onTapRefund,
                isDisabled = viewModel.isProcessing,
                accessibilityIdentifier =
                    "subscriptionManage.refund",
            )
        else -> Unit
    }
}
