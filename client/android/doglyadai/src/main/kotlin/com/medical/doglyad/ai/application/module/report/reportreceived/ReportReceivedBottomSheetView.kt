package com.medical.doglyad.ai.module.reportreceived

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

internal val LocalReportReceivedViewModel =
    staticCompositionLocalOf<ReportReceivedViewModel> {
        error(
            "ReportReceived owner is required",
        )
    }

@Composable
fun ReportReceivedBottomSheetView(
    viewModel: ReportReceivedViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isSending =
        when (state) {
            is ReportReceivedLoadingState -> true
            else -> false
        }
    var generationFailureCardHeight by remember {
        mutableStateOf(
            0.dp,
        )
    }
    val size = DTheme.current.size
    val density = LocalDensity.current
    val context = LocalContext.current
    CompositionLocalProvider(
        LocalReportReceivedViewModel provides viewModel,
    ) {
        DBottomSheet(
            type = DBottomSheetType.blur,
            title = viewModel.l10n[L10NKey.reportTitle],
            onDismiss = viewModel::onTapBack,
            fraction = 1.0,
            content = { toolbarHeight, bottomHeight ->
                Box(
                    Modifier.fillMaxSize(),
                ) {
                    DScrollVStack(
                        padding =
                            PaddingValues(
                                top =
                                    toolbarHeight + size.s16,
                                start = size.s16,
                                bottom =
                                    bottomHeight +
                                        size.s16 +
                                        if (viewModel.generationFailureTitle == null) 0.dp
                                        else
                                            generationFailureCardHeight +
                                                size.s8,
                                end = size.s16,
                            ),
                        content = {
                            ReportReceivedMarkdownView()
                        },
                    )
                    DAnimatedContent(
                        viewModel.generationFailureTitle,
                        viewModel.animation,
                        DTransition.moveBottom,
                        modifier =
                            Modifier.align(
                                    Alignment.BottomCenter,
                                )
                                .padding(
                                    horizontal = size.s16,
                                )
                                .padding(
                                    bottom =
                                        bottomHeight +
                                            size.s8,
                                )
                                .onSizeChanged {
                                    generationFailureCardHeight =
                                        with(
                                            density,
                                        ) {
                                            it.height.toDp()
                                        }
                                },
                    ) { title ->
                        if (title != null) {
                            DMessageCard(
                                DMessageType.error,
                                viewModel.l10n[title],
                                alignment = TextAlign.Center,
                                accessibilityIdentifier =
                                    "reportReceived.generationFailure",
                            )
                        }
                    }
                }
            },
            bottom =
                if (viewModel.isRetryAvailable || viewModel.isCompleted) {
                    {
                        Column(
                            Modifier.fillMaxWidth()
                                .padding(
                                    top = size.s8,
                                    start = size.s16,
                                    end = size.s16,
                                ),
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    size.s8,
                                ),
                        ) {
                            if (viewModel.isRetryAvailable)
                                DButton(
                                    title =
                                        viewModel.l10n[
                                                L10NKey
                                                    .reportGenerationRetryButton],
                                    action =
                                        viewModel::
                                            onTapRetryGeneration,
                                    image =
                                        com.medical.doglyad.ai.ui.R.drawable
                                            .refresh,
                                    accessibilityIdentifier =
                                        "reportReceived.retryGeneration",
                                )
                            if (viewModel.isCompleted) {
                                if (viewModel.isReportNavigationAvailable)
                                    DButton(
                                        title =
                                            viewModel.l10n[
                                                    L10NKey
                                                        .reportReceivedOpenReportButton],
                                        action =
                                            viewModel::
                                                onTapReport,
                                        isDisabled =
                                            isSending,
                                        accessibilityIdentifier =
                                            "reportReceived.openReport",
                                    )
                                ReportReceivedEmailButtonView()
                                Box(
                                    Modifier.padding(
                                        bottom = size.s10,
                                    ),
                                ) {
                                    DButton(
                                        title =
                                            viewModel.l10n[
                                                    L10NKey
                                                        .buttonCopy],
                                        action = {
                                            viewModel
                                                .onTapCopy(
                                                    context,
                                                )
                                        },
                                        image =
                                            com.medical.doglyad.ai.ui.R.drawable
                                                .copy,
                                        isDisabled =
                                            isSending,
                                        style =
                                            DButtonStyleType
                                                .textWeak,
                                        accessibilityIdentifier =
                                            "reportReceived.copy",
                                    )
                                }
                            }
                        }
                    }
                } else null,
            accessibilityIdentifier = "reportReceived.screen",
        )
    }
}
