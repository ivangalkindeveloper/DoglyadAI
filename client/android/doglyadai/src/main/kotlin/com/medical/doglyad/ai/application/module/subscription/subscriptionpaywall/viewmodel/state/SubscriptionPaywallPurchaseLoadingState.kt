package com.medical.doglyad.ai.module.subscriptionpaywall

import com.medical.doglyad.ai.domain.*

class SubscriptionPaywallPurchaseLoadingState
constructor(
    content: SubscriptionPaywallContentState,
    private val plan: SubscriptionPlan,
) :
    SubscriptionPaywallContentState(
        content,
    ) {
    override fun equals(
        other: Any?,
    ): Boolean =
        other is SubscriptionPaywallPurchaseLoadingState &&
            super.equals(
                other,
            ) &&
            plan == other.plan

    override fun hashCode(): Int = 31 * super.hashCode() + plan.hashCode()
}
