package com.medical.doglyad.ai.module.reportreceived

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun ReportReceivedLoadingView() {
    val viewModel = LocalReportReceivedViewModel.current
    DText(
        viewModel.l10n[
                L10NKey.reportReceivedGeneratingLabel],
        modifier =
            Modifier.fillMaxWidth()
                .dShimmer(
                    isContentMasked = true,
                ),
        font = DTheme.current.typography.textSmall,
        color = DTheme.current.color.grayscaleBackgroundWeak,
        accessibilityIdentifier = "reportReceived.generating",
    )
}
