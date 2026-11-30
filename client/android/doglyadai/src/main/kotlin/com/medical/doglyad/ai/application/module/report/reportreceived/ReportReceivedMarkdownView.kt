package com.medical.doglyad.ai.module.reportreceived

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.ui.*

@Composable
fun ReportReceivedMarkdownView() {
    val viewModel = LocalReportReceivedViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val streamId = state.report.actualModelReport.id
    if (viewModel.isWaitingForFirstToken) ReportReceivedLoadingView()
    else
        Box(
            Modifier.dShimmer(
                viewModel.isGenerating,
                cornerRadius = 0.dp,
                isContentMasked = true,
            ),
        ) {
            DStreamingMarkdown(
                streamId,
                viewModel.displayedMarkdownText,
                viewModel.isGenerating,
                textColor =
                    DTheme.current.color
                        .grayscaleBackgroundWeak,
                accessibilityIdentifier = "report.content",
            )
        }
}
