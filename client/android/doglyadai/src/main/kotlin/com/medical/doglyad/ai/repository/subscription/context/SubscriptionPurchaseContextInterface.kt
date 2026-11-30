package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.domain.SubscriptionPurchaseOutcome

interface SubscriptionPurchaseContextInterface {
    suspend fun check(): SubscriptionPurchaseOutcome

    suspend fun resume(): SubscriptionPurchaseOutcome?
}
