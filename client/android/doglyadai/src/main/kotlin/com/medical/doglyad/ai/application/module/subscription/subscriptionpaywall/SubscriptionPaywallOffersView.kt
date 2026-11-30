package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallOffersView(
    state: SubscriptionPaywallContentState,
) {
    SubscriptionPaywallSegmentTypeView(
        state,
    )
    SubscriptionPaywallFeaturesView(
        state,
    )
    SubscriptionPaywallPlansView(
        state,
    )
    SubscriptionPaywallAutoRenewalView(
        state,
    )
    SubscriptionPaywallFooterLinksView()
}
