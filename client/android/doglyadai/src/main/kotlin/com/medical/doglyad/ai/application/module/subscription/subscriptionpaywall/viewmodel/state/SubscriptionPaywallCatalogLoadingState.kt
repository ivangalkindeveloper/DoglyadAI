package com.medical.doglyad.ai.module.subscriptionpaywall

import com.medical.doglyad.ai.domain.*

data class SubscriptionPaywallCatalogLoadingState
constructor(
    val previousState: SubscriptionPaywallContentState? =
        null,
) : SubscriptionPaywallStateInterface
