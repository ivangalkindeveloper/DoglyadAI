package com.medical.doglyad.ai.module.subscriptionautorenewaldisabling

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionAutoRenewalDisablingBottomSheetView(
    viewModel: SubscriptionAutoRenewalDisablingViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DInfoBottomSheet(
        fraction = .6,
        title =
            viewModel.l10n[
                    L10NKey
                        .subscriptionAutoRenewalDisablingTitle],
        image =
            com.medical.doglyad.ai.ui.R.drawable
                .doglyad_question,
        description =
            viewModel.l10n[
                    L10NKey
                        .subscriptionAutoRenewalDisablingDescription],
        buttonTitle =
            viewModel.l10n[
                    L10NKey
                        .subscriptionAutoRenewalDisablingConfirmButton],
        onTap = viewModel::onTapConfirm,
        onDismiss = viewModel::onTapBack,
        isLoading =
            when (state) {
                is SubscriptionAutoRenewalDisablingLoadingState -> true
                is SubscriptionAutoRenewalDisablingInitialState -> false
            },
        accessibilityIdentifier =
            "subscriptionAutoRenewalDisabling.confirmation",
    )
}
