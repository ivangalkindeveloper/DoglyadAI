package com.medical.doglyad.ai.module.subscriptionautorenewaldisabling

class SubscriptionAutoRenewalDisablingLoadingState constructor() :
    SubscriptionAutoRenewalDisablingStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is SubscriptionAutoRenewalDisablingLoadingState

    override fun hashCode(): Int = javaClass.hashCode()
}
