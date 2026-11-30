package com.medical.doglyad.ai.application.viewmodel.subscription

class SubscriptionRootInactiveState constructor() : SubscriptionRootStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
