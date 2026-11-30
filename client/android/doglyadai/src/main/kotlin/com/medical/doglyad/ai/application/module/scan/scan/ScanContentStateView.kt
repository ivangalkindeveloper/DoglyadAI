package com.medical.doglyad.ai.module.scan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun ScanContentStateView(
    focus: MutableState<ScanFocus?>,
    toolbarHeight: Dp,
    isProcessing: Boolean,
    isMediaSelectionDisabled: Boolean,
) {
    val viewModel = LocalScanViewModel.current
    val theme = DTheme.current
    DFocusScrollView(
        focus.value,
        content = {
            Column(
                Modifier.padding(
                    top = toolbarHeight + theme.size.s16,
                    bottom = theme.size.s136 * 2,
                ),
            ) {
                if (viewModel.photos.isEmpty()) {
                    Box(
                        Modifier.padding(
                                horizontal = theme.size.s16,
                            )
                            .padding(
                                bottom = theme.size.s4,
                            ),
                    ) {
                        ScanMediaButtonView(
                            action = viewModel::onTapImport,
                            isDisabled =
                                isMediaSelectionDisabled ||
                                    isProcessing,
                        )
                    }
                }
                ScanPhotoListView(
                    isProcessing,
                )
                ScanFormView(
                    focus,
                    isProcessing,
                )
            }
        },
    )
}
