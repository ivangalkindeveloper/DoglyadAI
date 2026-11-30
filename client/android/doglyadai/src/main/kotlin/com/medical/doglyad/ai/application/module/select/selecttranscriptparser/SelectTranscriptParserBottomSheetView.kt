package com.medical.doglyad.ai.module.selecttranscriptparser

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
fun SelectTranscriptParserBottomSheetView(
    viewModel: SelectTranscriptParserViewModel,
) {

    val state by viewModel.state.collectAsState()
    DBottomSheet(
        title =
            viewModel.l10n[
                    L10NKey.selectTranscriptParserTitle],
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
                    viewModel.options.forEach { option ->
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
                            isDisabled =
                                when (option) {
                                    TranscriptParserType.geminiNano -> !state.isGeminiNanoAvailable
                                    TranscriptParserType.server -> false
                                },
                            accessibilityIdentifier =
                                "selectTranscriptParser.${option.name}",
                        )
                    }
                },
            )
        },
    )
}
