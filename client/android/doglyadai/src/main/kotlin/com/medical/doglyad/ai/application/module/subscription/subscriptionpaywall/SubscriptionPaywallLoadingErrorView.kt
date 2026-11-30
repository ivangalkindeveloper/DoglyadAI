package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallLoadingErrorView(
    state: SubscriptionPaywallCatalogErrorState,
) {
    com.medical.doglyad.ai.application.view.ErrorBodyView(
        state.errorDescription,
    )
}
