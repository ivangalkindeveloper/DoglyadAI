package com.medical.doglyad.ai.module.subscriptionpaywall

import com.medical.doglyad.ai.domain.*

class SubscriptionPaywallPaymentPendingState
constructor(
    tiers: List<SubscriptionTier>,
    plans: List<SubscriptionPlan>,
    selectedType: SubscriptionType,
    selectedPlanID: String?,
    isAutoRenewing: Boolean = true,
) :
    SubscriptionPaywallSuccessState(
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

    override fun copy(
        selectedType: SubscriptionType,
        selectedPlanID: String?,
        isAutoRenewing: Boolean,
    ): SubscriptionPaywallPaymentPendingState =
        SubscriptionPaywallPaymentPendingState(
            tiers,
            plans,
            selectedType,
            selectedPlanID,
            isAutoRenewing,
        )
}
