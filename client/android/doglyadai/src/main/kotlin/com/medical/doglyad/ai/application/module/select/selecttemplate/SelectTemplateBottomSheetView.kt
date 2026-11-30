package com.medical.doglyad.ai.module.selecttemplate

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

internal val LocalSelectTemplateViewModel =
    staticCompositionLocalOf<SelectTemplateViewModel> {
        error(
            "SelectTemplateBottomSheetView provides its model",
        )
    }

@Composable
fun SelectTemplateBottomSheetView(
    viewModel: SelectTemplateViewModel,
) {
    val theme = DTheme.current
    CompositionLocalProvider(
        LocalSelectTemplateViewModel provides viewModel,
    ) {
        DBottomSheet(
            title =
                viewModel.l10n[L10NKey.selectTemplateTitle],
            onDismiss = viewModel::onTapBack,
            fraction = .6,
            content = { toolbarHeight, bottomHeight ->
                DScrollVStack(
                    padding =
                        PaddingValues(
                            top =
                                toolbarHeight +
                                    theme.size.s16,
                            bottom =
                                bottomHeight +
                                    theme.size.s16,
                            start = theme.size.s16,
                            end = theme.size.s16,
                        ),
                    spacing = theme.size.s4,
                    content = { SelectTemplateStateView() },
                )
            },
        )
    }
}
