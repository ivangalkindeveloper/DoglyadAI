package com.medical.doglyad.ai.module.selecttranscriber

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun SelectTranscriberBottomSheetView(
    viewModel: SelectTranscriberViewModel,
) {

    val state by viewModel.state.collectAsState()
    DBottomSheet(
        title =
            viewModel.l10n[L10NKey.selectTranscriberTitle],
        onDismiss = viewModel::onTapBack,
        fraction = 0.8,
        content = { toolbarInset, bottomInset ->
            DScrollVStack(
                spacing = DTheme.current.size.s8,
                padding =
                    androidx.compose.foundation.layout
                        .PaddingValues(
                            top =
                                toolbarInset +
                                    DTheme.current.size.s16,
                            bottom =
                                bottomInset +
                                    DTheme.current.size.s16,
                            start = DTheme.current.size.s16,
                            end = DTheme.current.size.s16,
                        ),
                content = {
                    state.options.forEach { option ->
                        DListButtonCard(
                            title =
                                viewModel.l10n[
                                        option.titleKey],
                            description =
                                viewModel.l10n[
                                        option
                                            .descriptionKey],
                            action = {
                                viewModel.onSelect(
                                    option,
                                )
                            },
                            isSelected =
                                viewModel.currentValue ==
                                    option,
                            accessibilityIdentifier =
                                "selectTranscriber.${option.name}",
                        )
                    }
                },
            )
        },
    )
}
