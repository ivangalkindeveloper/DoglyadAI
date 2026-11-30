package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionManageActionsView(
    state: SubscriptionManageSuccessState,
) {
    val viewModel = LocalSubscriptionManageViewModel.current
    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                DTheme.current.size.s8,
            ),
    ) {
        DListButtonCard(
            title =
                viewModel.l10n[
                        L10NKey
                            .subscriptionManageChangeTypeButton],
            description =
                viewModel.l10n[
                        L10NKey
                            .subscriptionManageChangeTypeDescription],
            action = viewModel::onTapChangeType,
            isDisabled = !viewModel.isChangePlanAvailable,
            accessibilityIdentifier =
                "subscriptionManage.changeType",
        )
        DListButtonCard(
            title =
                viewModel.l10n[
                        L10NKey
                            .subscriptionManageRestoreButton],
            description =
                viewModel.l10n[
                        L10NKey
                            .subscriptionManageRestoreDescription],
            action = viewModel::onTapRestore,
            isDisabled = viewModel.isProcessing,
            accessibilityIdentifier =
                "subscriptionManage.restore",
        )
        if (viewModel.isManageAvailable)
            DListButtonCard(
                title = viewModel.manageTitle,
                description = viewModel.manageDescription,
                action = viewModel::onTapSubscriptionManage,
                isDisabled = viewModel.isProcessing,
            )
        SubscriptionManageAutoRenewalView(
            (state as? SubscriptionManageActiveState)?.status,
        )
    }
}
