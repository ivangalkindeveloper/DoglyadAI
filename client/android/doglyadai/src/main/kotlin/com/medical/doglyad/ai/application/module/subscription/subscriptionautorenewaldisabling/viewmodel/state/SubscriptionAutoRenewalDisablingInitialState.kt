package com.medical.doglyad.ai.module.subscriptionautorenewaldisabling

class SubscriptionAutoRenewalDisablingInitialState constructor() :
    SubscriptionAutoRenewalDisablingStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is SubscriptionAutoRenewalDisablingInitialState

    override fun hashCode(): Int = javaClass.hashCode()
}
