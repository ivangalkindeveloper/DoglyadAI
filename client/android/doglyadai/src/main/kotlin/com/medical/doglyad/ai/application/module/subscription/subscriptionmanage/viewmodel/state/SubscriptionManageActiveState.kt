package com.medical.doglyad.ai.module.subscriptionmanage

import com.medical.doglyad.ai.domain.*

class SubscriptionManageActiveState
constructor(
    catalog: BillingProductsResponse,
    val status: SubscriptionStatus,
    val tier: SubscriptionTier,
) :
    SubscriptionManageSuccessState(
        catalog,
    ) {
    val planTitle: String?
        get() = catalog.products.firstOrNull { it.id == status.planId }?.title

    override fun equals(
        other: Any?,
    ): Boolean =
        other is SubscriptionManageActiveState &&
            super.equals(
                other,
            ) &&
            status == other.status &&
            tier == other.tier

    override fun hashCode(): Int =
        31 * (31 * super.hashCode() + status.hashCode()) + tier.hashCode()
}
