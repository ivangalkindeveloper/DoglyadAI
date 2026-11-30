package com.medical.doglyad.ai.module.subscriptionpaywall

import com.medical.doglyad.ai.domain.*

open class SubscriptionPaywallSuccessState
constructor(
    tiers: List<SubscriptionTier>,
    plans: List<SubscriptionPlan>,
    selectedType: SubscriptionType,
    selectedPlanID: String?,
    isAutoRenewing: Boolean = true,
) :
    SubscriptionPaywallContentState(
        tiers,
        plans,
        selectedType,
        selectedPlanID,
        isAutoRenewing,
    ) {
    constructor(
        content: SubscriptionPaywallContentState,
    ) : this(
        content.tiers,
        content.plans,
        content.selectedType,
        content.selectedPlanID,
        content.isAutoRenewing,
    )

    open fun copy(
        selectedType: SubscriptionType = this.selectedType,
        selectedPlanID: String? = this.selectedPlanID,
        isAutoRenewing: Boolean = this.isAutoRenewing,
    ): SubscriptionPaywallSuccessState =
        SubscriptionPaywallSuccessState(
            tiers,
            plans,
            selectedType,
            selectedPlanID,
            isAutoRenewing,
        )
}
