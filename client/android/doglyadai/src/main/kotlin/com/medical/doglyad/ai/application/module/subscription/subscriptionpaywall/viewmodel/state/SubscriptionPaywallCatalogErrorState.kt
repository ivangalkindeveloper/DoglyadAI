package com.medical.doglyad.ai.module.subscriptionpaywall

import com.medical.doglyad.ai.domain.*

data class SubscriptionPaywallCatalogErrorState
constructor(
    val errorDescription: String,
) : SubscriptionPaywallStateInterface
