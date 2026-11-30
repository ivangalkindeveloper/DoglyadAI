package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallSegmentTypeView(
    state: SubscriptionPaywallContentState,
) {
    val theme = DTheme.current
    val viewModel = LocalSubscriptionPaywallViewModel.current
    Box(
        Modifier.padding(
            bottom = theme.size.s8,
        ),
    ) {
        Box {
            DCardBackground(
                theme.size.s64,
                color = theme.color.grayscaleInput,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                Modifier.padding(
                    theme.size.s4,
                ),
            ) {
                DSegment(
                    state.selectedType,
                    state.tiers.map { tier ->
                        DSegmentItem(
                            tier.id,
                            tier.title,
                        ) {
                            viewModel.onSelectType(
                                tier.id,
                            )
                        }
                    },
                    isDisabled = viewModel.isProcessing,
                )
            }
        }
    }
}
