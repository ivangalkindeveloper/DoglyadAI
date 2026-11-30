package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallPlansView(
    state: SubscriptionPaywallContentState,
) {
    val theme = DTheme.current
    Column(
        Modifier.padding(
            bottom = theme.size.s8,
        ),
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
    ) {
        state.displayedPlans.forEach { plan ->
            key(
                plan.id,
            ) {
                SubscriptionPaywallPlanCardView(
                    state,
                    plan,
                )
            }
        }
    }
}
