package com.medical.doglyad.ai.module.subscriptionmanage

import com.medical.doglyad.ai.domain.*

class SubscriptionManageInactiveState
constructor(
    catalog: BillingProductsResponse,
    val notice: String? = null,
) :
    SubscriptionManageSuccessState(
        catalog,
    ) {
    override fun equals(
        other: Any?,
    ): Boolean =
        other is SubscriptionManageInactiveState &&
            super.equals(
                other,
            ) &&
            notice == other.notice

    override fun hashCode(): Int = 31 * super.hashCode() + (notice?.hashCode() ?: 0)
}
