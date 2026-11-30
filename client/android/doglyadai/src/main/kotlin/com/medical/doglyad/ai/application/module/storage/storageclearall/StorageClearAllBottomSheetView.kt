package com.medical.doglyad.ai.module.storageclearall

import androidx.compose.runtime.Composable
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun StorageClearAllBottomSheetView(
    viewModel: StorageClearAllViewModel,
) {
    DInfoBottomSheet(
        fraction = 0.5,
        title =
            viewModel.l10n[
                    L10NKey.storageClearAllWarningTitle],
        image =
            com.medical.doglyad.ai.ui.R.drawable
                .doglyad_question,
        description =
            viewModel.l10n[
                    L10NKey
                        .storageClearAllWarningDescription],
        buttonTitle = viewModel.l10n[L10NKey.buttonClearAll],
        onTap = viewModel::onTapConfirm,
        onDismiss = viewModel::onTapBack,
        accessibilityIdentifier = "storageClearAll.sheet",
        buttonAccessibilityIdentifier =
            "storageClearAll.confirm",
    )
}
