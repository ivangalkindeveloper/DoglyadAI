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
fun ScanSpeechButtonView() {
    val viewModel = LocalScanViewModel.current
    when (
        viewModel.subscriptionAvailability(
            SubscriptionPaidFeature
                .formCompletionViaMicrophone,
        )
    ) {
        SubscriptionFeatureAvailability.available,
        SubscriptionFeatureAvailability.offered -> ScanSpeechStateButtonView()
        SubscriptionFeatureAvailability.unavailable -> Unit
    }
}
