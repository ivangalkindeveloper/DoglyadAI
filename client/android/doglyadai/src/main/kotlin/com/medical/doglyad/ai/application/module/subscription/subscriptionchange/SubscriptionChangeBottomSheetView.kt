package com.medical.doglyad.ai.module.subscriptionchange

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionChangeBottomSheetView(
    viewModel: SubscriptionChangeViewModel,
) {
    DInfoBottomSheet(
        fraction = .6,
        title =
            viewModel.l10n[L10NKey.subscriptionChangeTitle],
        image =
            com.medical.doglyad.ai.ui.R.drawable
                .doglyad_question,
        description =
            viewModel.l10n[viewModel.descriptionKey],
        buttonTitle =
            viewModel.l10n[
                    L10NKey.subscriptionChangeConfirmButton],
        onTap = viewModel::onTapConfirm,
        onDismiss = viewModel::onTapBack,
        accessibilityIdentifier =
            "subscriptionChange.confirmation",
    )
}
