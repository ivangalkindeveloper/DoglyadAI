package com.medical.doglyad.ai.module.scan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.R

@Composable
fun ScanKeyboardToolbarView(
    isProcessing: Boolean,
) {
    val viewModel = LocalScanViewModel.current
    val speechButton: (@Composable () -> Unit)? =
        when (
            viewModel.subscriptionAvailability(
                SubscriptionPaidFeature
                    .formCompletionViaMicrophone,
            )
        ) {
            SubscriptionFeatureAvailability.available,
            SubscriptionFeatureAvailability.offered -> {
                {
                    DToolbarButton(
                        DToolbarButton.Style.primaryDefault,
                        viewModel.speechButtonBadge,
                        DToolbarButton.Content.Icon(
                            R.drawable.microphone,
                        ),
                        viewModel::onTapSpeech,
                    )
                }
            }
            SubscriptionFeatureAvailability.unavailable -> null
        }
    DToolbar(
        onTapUp =
            if (viewModel.isPreviousFieldFocusable) viewModel::onTapToolbarUp
            else null,
        onTapDown =
            if (viewModel.isNextFieldFocusable) viewModel::onTapToolbarDown
            else null,
        onTapDone = viewModel::unfocus,
        trailButtons =
            listOfNotNull(
                speechButton,
                {
                    DToolbarButton(
                        DToolbarButton.Style.primaryDefault,
                        content =
                            DToolbarButton.Content.Text(
                                viewModel.l10n[
                                        L10NKey
                                            .buttonGenerate],
                            ),
                        action = viewModel::onTapScan,
                        isDisabled = isProcessing,
                    )
                },
            ),
        isDisabled = isProcessing,
    )
}
