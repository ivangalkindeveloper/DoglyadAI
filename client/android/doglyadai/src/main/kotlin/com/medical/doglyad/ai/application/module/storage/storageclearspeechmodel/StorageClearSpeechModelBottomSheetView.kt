package com.medical.doglyad.ai.module.storageclearspeechmodel

import androidx.compose.runtime.Composable
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun StorageClearSpeechModelBottomSheetView(
    viewModel: StorageClearSpeechModelViewModel,
) {
    DInfoBottomSheet(
        fraction = 0.5,
        title =
            viewModel.l10n[
                    L10NKey
                        .storageClearSpeechModelWarningTitle],
        image =
            com.medical.doglyad.ai.ui.R.drawable
                .doglyad_question,
        description =
            viewModel.l10n[
                    L10NKey
                        .storageClearSpeechModelWarningDescription],
        buttonTitle = viewModel.l10n[L10NKey.buttonDelete],
        onTap = viewModel::onTapConfirm,
        onDismiss = viewModel::onTapBack,
        accessibilityIdentifier =
            "storageClearSpeechModel.sheet",
        buttonAccessibilityIdentifier =
            "storageClearSpeechModel.confirm",
    )
}
