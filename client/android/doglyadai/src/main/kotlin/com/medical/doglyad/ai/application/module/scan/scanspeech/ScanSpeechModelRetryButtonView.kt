package com.medical.doglyad.ai.module.scanspeech

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.speech.*
import com.medical.doglyad.ai.ui.*

@Composable
fun ScanSpeechModelRetryButtonView(
    preparation: DSpeechModelPreparationStatus,
) {
    val viewModel = LocalScanSpeechViewModel.current
    when (preparation) {
        DSpeechModelPreparationStatus.Failed ->
            DButton(
                title =
                    viewModel.l10n[
                            L10NKey
                                .scanSpeechModelRetryButton],
                action =
                    viewModel::onTapRetryModelPreparation,
            )
        else -> Unit
    }
}
