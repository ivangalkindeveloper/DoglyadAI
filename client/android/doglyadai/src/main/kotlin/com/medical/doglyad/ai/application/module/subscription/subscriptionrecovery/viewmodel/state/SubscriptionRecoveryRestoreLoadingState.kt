package com.medical.doglyad.ai.module.subscriptionrecovery

class SubscriptionRecoveryRestoreLoadingState constructor() : SubscriptionRecoveryStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is SubscriptionRecoveryRestoreLoadingState

    override fun hashCode(): Int = javaClass.hashCode()
}
