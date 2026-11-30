package com.medical.doglyad.ai.module.photoremark

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun PhotoRemarkBottomSheetView(
    viewModel: PhotoRemarkViewModel,
) {
    val theme = DTheme.current
    DBottomSheet(
        type = DBottomSheetType.blur,
        title = viewModel.l10n[L10NKey.photoRemarkTitle],
        onDismiss = viewModel::onTapBack,
        fraction = 0.45,
        content = { toolbarHeight, bottomHeight ->
            DScrollVStack(
                spacing = theme.size.s16,
                padding =
                    PaddingValues(
                        top = toolbarHeight + theme.size.s16,
                        bottom =
                            bottomHeight + theme.size.s16,
                        start = theme.size.s16,
                        end = theme.size.s16,
                    ),
                content = {
                    DText(
                        viewModel.title,
                        font =
                            theme.typography
                                .displaySmallBold,
                        color =
                            theme.color.grayscaleBackground,
                    )
                    DMarkdown(
                        viewModel.description,
                        textColor =
                            theme.color
                                .grayscaleBackgroundWeak,
                    )
                },
            )
        },
        bottom = {
            Box(
                Modifier.padding(
                    horizontal = theme.size.s16,
                ),
            ) {
                DButton(
                    title =
                        viewModel.l10n[L10NKey.buttonBack],
                    action = viewModel::onTapBack,
                    accessibilityIdentifier =
                        "photoRemark.back",
                )
            }
        },
        accessibilityIdentifier = "photoRemark.sheet",
    )
}
