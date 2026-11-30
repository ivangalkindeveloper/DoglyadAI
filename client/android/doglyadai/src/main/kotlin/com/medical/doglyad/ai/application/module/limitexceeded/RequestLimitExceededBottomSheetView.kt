package com.medical.doglyad.ai.module.requestlimitexceeded

import androidx.compose.runtime.Composable
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.DInfoBottomSheet
import com.medical.doglyad.ai.ui.R

@Composable
fun RequestLimitExceededBottomSheetView(
    viewModel: RequestLimitExceededViewModel,
) {
    DInfoBottomSheet(
        fraction = 0.5,
        title =
            viewModel.l10n[
                    L10NKey.requestLimitExceededTitle],
        image = R.drawable.stars,
        description =
            viewModel.l10n[
                    L10NKey.requestLimitExceededDescription],
        buttonTitle =
            viewModel.l10n[L10NKey.buttonSubscriptionManage],
        onTap = viewModel::onTapUpgrade,
        onDismiss = viewModel::onTapBack,
        accessibilityIdentifier =
            "requestLimitExceeded.sheet",
        buttonAccessibilityIdentifier =
            "requestLimitExceeded.upgrade",
    )
}
