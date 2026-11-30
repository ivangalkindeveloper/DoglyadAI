package com.medical.doglyad.ai.module.subscriptionpaywall

import com.medical.doglyad.ai.domain.*

class SubscriptionPaywallRestoreLoadingState
constructor(
    val previousState: SubscriptionPaywallContentState,
) :
    SubscriptionPaywallContentState(
        previousState,
    ) {
    override fun equals(
        other: Any?,
    ): Boolean =
        other is SubscriptionPaywallRestoreLoadingState &&
            super.equals(
                other,
            ) &&
            previousState == other.previousState

    override fun hashCode(): Int = 31 * super.hashCode() + previousState.hashCode()
}
