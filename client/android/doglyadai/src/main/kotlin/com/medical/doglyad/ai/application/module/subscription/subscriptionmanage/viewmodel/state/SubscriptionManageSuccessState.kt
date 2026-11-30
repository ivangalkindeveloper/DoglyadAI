package com.medical.doglyad.ai.module.subscriptionmanage

import com.medical.doglyad.ai.domain.*

abstract class SubscriptionManageSuccessState
constructor(
    val catalog: BillingProductsResponse,
) : SubscriptionManageStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean =
        other is SubscriptionManageSuccessState &&
            javaClass == other.javaClass &&
            catalog == other.catalog

    override fun hashCode(): Int = 31 * javaClass.hashCode() + catalog.hashCode()
}
