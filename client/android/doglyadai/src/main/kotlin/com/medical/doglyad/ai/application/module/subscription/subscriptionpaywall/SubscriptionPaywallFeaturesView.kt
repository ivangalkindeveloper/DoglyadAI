package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallFeaturesView(
    state: SubscriptionPaywallContentState,
) {
    val theme = DTheme.current
    Column(
        Modifier.fillMaxWidth()
            .padding(
                bottom = theme.size.s8,
            ),
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s10,
            ),
    ) {
        state.selectedTier?.features.orEmpty().forEach { feature ->
            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s8,
                    ),
                verticalAlignment = Alignment.Top,
            ) {
                DIcon(
                    com.medical.doglyad.ai.ui.R.drawable
                        .check,
                    color = theme.color.successDefault,
                )
                DText(
                    feature,
                    font = theme.typography.textSmall,
                )
            }
        }
    }
}
