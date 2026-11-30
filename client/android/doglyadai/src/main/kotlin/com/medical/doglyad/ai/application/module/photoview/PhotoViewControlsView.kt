package com.medical.doglyad.ai.module.photoview

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*

@Composable
fun PhotoViewControlsView() {
    val viewModel = LocalPhotoViewViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    Column(
        Modifier.testTag(
                "photoView.controls",
            )
            .dMaterial(
                DMaterial.ultraThinMaterial,
                RoundedCornerShape(
                    theme.size.cardCornerRadius,
                ),
            )
            .padding(
                theme.size.s16,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
    ) {
        DText(
            viewModel.l10n.text(
                L10NKey.photoViewPageLabel,
                mapOf(
                    L10NParameter.current to
                        state.currentPage.toString(),
                    L10NParameter.total to
                        state.photos.size.toString(),
                ),
            ),
            font = theme.typography.textSmall,
            alignment = TextAlign.Center,
        )
        if (
            viewModel
                .remarkPoints(
                    state.selectedPhotoID,
                )
                .isNotEmpty()
        ) {
            Row(
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s16,
                    ),
            ) {
                DText(
                    viewModel.l10n[
                            L10NKey
                                .photoViewShowRemarksLabel],
                    font = theme.typography.textSmall,
                )
                DToggle(
                    title = "",
                    value = state.isRemarksVisible,
                    onCheckedChanged =
                        viewModel::setRemarksVisibility,
                    accessibilityIdentifier =
                        "photoView.remarksVisible",
                )
            }
        }
    }
}
