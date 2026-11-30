package com.medical.doglyad.ai.module.permission

import androidx.compose.runtime.Composable
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun PermissionBottomSheetView(
    viewModel: PermissionViewModel,
) {
    DInfoBottomSheet(
        fraction = 0.5,
        title = viewModel.title,
        image =
            com.medical.doglyad.ai.ui.R.drawable
                .doglyad_question,
        description = viewModel.description,
        buttonTitle =
            viewModel.l10n[L10NKey.buttonOpenSettings],
        onTap = viewModel::onTapOpenSettings,
        onDismiss = viewModel::onTapBack,
        accessibilityIdentifier = "permission.sheet",
        buttonAccessibilityIdentifier =
            "permission.openSettings",
    )
}
