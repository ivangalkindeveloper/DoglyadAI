package com.medical.doglyad.ai.module.importmedia

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.R

@Composable
fun ImportMediaBottomSheetView(
    viewModel: ImportMediaViewModel,
) {
    val theme = DTheme.current
    DBottomSheet(
        title = viewModel.l10n[L10NKey.importMediaTitle],
        fraction = .25,
        onDismiss = viewModel::onTapBack,
        content = { toolbarHeight, _ ->
            Column(
                Modifier.fillMaxSize()
                    .padding(
                        top = toolbarHeight + theme.size.s16,
                    )
                    .padding(
                        horizontal = theme.size.s16,
                    ),
                verticalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s8,
                    ),
            ) {
                DListButton(
                    R.drawable.camera,
                    viewModel.l10n[L10NKey.buttonCamera],
                    action = viewModel::onTapCamera,
                    accessibilityIdentifier =
                        "importMedia.camera",
                )
                DListButton(
                    R.drawable.image,
                    viewModel.l10n[L10NKey.buttonGallery],
                    action = viewModel::onTapGallery,
                    accessibilityIdentifier =
                        "importMedia.gallery",
                )
                Spacer(
                    Modifier.weight(
                        1f,
                    ),
                )
            }
        },
    )
}
