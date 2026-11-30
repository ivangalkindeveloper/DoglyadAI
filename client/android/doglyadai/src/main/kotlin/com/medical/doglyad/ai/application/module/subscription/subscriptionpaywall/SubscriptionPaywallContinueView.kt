package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallContinueView(
    state: SubscriptionPaywallStateInterface,
) {
    val viewModel = LocalSubscriptionPaywallViewModel.current
    when (state) {
        is SubscriptionPaywallCatalogLoadingState -> Unit
        is SubscriptionPaywallCatalogErrorState ->
            Box(
                Modifier.padding(
                    DTheme.current.size.s16,
                ),
            ) {
                DButton(
                    title =
                        viewModel.l10n[
                                L10NKey
                                    .subscriptionPaywallRetryButton],
                    action = viewModel::onTapRetry,
                    accessibilityIdentifier = "paywall.retry",
                )
            }
        is SubscriptionPaywallRestoreLoadingState ->
            SubscriptionPaywallContinueView(
                state.previousState,
            )
        is SubscriptionPaywallOperationErrorState ->
            SubscriptionPaywallContinueView(
                state.previousState,
            )
        is SubscriptionPaywallContentState ->
            Box(
                Modifier.padding(
                    DTheme.current.size.s16,
                ),
            ) {
                DButton(
                    title =
                        viewModel.l10n[
                                L10NKey
                                    .subscriptionPaywallContinueButton],
                    action = viewModel::onTapContinue,
                    isLoading = viewModel.isProcessing,
                    isDisabled =
                        !viewModel.isProcessing &&
                            !viewModel.isContinueEnabled,
                    accessibilityIdentifier =
                        "paywall.continue",
                )
            }
    }
}
