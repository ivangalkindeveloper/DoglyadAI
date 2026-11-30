package com.medical.doglyad.ai.module.storageclearprotocols

import androidx.compose.runtime.Composable
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun StorageClearProtocolsBottomSheetView(
    viewModel: StorageClearProtocolsViewModel,
) {
    DInfoBottomSheet(
        fraction = 0.5,
        title =
            viewModel.l10n[
                    L10NKey
                        .storageClearProtocolsWarningTitle],
        image =
            com.medical.doglyad.ai.ui.R.drawable
                .doglyad_question,
        description =
            viewModel.l10n[
                    L10NKey
                        .storageClearProtocolsWarningDescription],
        buttonTitle = viewModel.l10n[L10NKey.buttonDelete],
        onTap = viewModel::onTapConfirm,
        onDismiss = viewModel::onTapBack,
        accessibilityIdentifier =
            "storageClearProtocols.sheet",
        buttonAccessibilityIdentifier =
            "storageClearProtocols.confirm",
    )
}
