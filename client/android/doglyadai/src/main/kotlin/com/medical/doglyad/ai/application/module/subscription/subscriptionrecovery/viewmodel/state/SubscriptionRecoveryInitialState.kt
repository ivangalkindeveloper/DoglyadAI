package com.medical.doglyad.ai.module.subscriptionrecovery

class SubscriptionRecoveryInitialState constructor() : SubscriptionRecoveryStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is SubscriptionRecoveryInitialState

    override fun hashCode(): Int = javaClass.hashCode()
}
