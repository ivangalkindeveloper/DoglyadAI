package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionManageContentView(
    state: SubscriptionManageSuccessState,
) {
    val viewModel = LocalSubscriptionManageViewModel.current
    val theme = DTheme.current
    when (state) {
        is SubscriptionManageActiveState -> {
            SubscriptionManageSummaryCardView(
                state,
            )
            SubscriptionManageRenewalNoticeView(
                state.status,
            )
        }
        is SubscriptionManageInactiveState ->
            SubscriptionManageEmptyCardView(
                state,
            )
    }
    SubscriptionManageActionsView(
        state,
    )
    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
    ) {
        DListButtonCard(
            title =
                viewModel.l10n[
                        L10NKey
                            .subscriptionManageCopyRecoveryKeyButton],
            description =
                viewModel.l10n[
                        L10NKey
                            .subscriptionManageRecoveryDescription],
            action = viewModel::onTapCopyRecoveryKey,
            isDisabled = viewModel.isProcessing,
            accessibilityIdentifier =
                "subscriptionManage.copyRecoveryKey",
        )
        DListButtonCard(
            title =
                viewModel.l10n[
                        L10NKey
                            .subscriptionManageSupportButton],
            description =
                viewModel.l10n[
                        L10NKey
                            .subscriptionManageSupportDescription],
            action = viewModel::onTapSupport,
            isDisabled = viewModel.isProcessing,
            accessibilityIdentifier =
                "subscriptionManage.support",
        )
        SubscriptionManageRefundCardView(
            state,
        )
    }
}
