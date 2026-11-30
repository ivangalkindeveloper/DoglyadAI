package com.medical.doglyad.ai.module.subscriptionpaywall

import com.medical.doglyad.ai.domain.*

class SubscriptionPaywallOperationErrorState
constructor(
    private val errorDescription: String,
    val previousState: SubscriptionPaywallContentState,
) :
    SubscriptionPaywallContentState(
        previousState,
    ) {
    override fun equals(
        other: Any?,
    ): Boolean =
        other is SubscriptionPaywallOperationErrorState &&
            super.equals(
                other,
            ) &&
            errorDescription == other.errorDescription &&
            previousState == other.previousState

    override fun hashCode(): Int =
        listOf(
                super.hashCode(),
                errorDescription,
                previousState,
            )
            .hashCode()
}
