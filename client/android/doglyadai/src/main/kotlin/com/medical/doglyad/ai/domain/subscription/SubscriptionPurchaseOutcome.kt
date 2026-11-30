package com.medical.doglyad.ai.domain

sealed class SubscriptionPurchaseOutcome protected constructor() {
    data object Cancelled : SubscriptionPurchaseOutcome()

    data object Pending : SubscriptionPurchaseOutcome()

    data class Completed
    constructor(
        private val status: SubscriptionStatus?,
    ) : SubscriptionPurchaseOutcome()
}
