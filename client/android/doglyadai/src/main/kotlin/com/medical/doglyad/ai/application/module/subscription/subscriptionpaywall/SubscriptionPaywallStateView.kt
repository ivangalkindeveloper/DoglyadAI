package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallStateView(
    state: SubscriptionPaywallStateInterface,
) {
    when (state) {
        is SubscriptionPaywallCatalogLoadingState -> SubscriptionPaywallLoadingView()
        is SubscriptionPaywallRestoreLoadingState ->
            SubscriptionPaywallStateView(
                state.previousState,
            )
        is SubscriptionPaywallCatalogErrorState ->
            SubscriptionPaywallLoadingErrorView(
                state,
            )
        is SubscriptionPaywallOperationErrorState ->
            SubscriptionPaywallFailedContentView(
                state,
            )
        is SubscriptionPaywallContentState ->
            SubscriptionPaywallOffersView(
                state,
            )
    }
}
