package com.medical.doglyad.ai.module.subscriptionpaywall

import com.medical.doglyad.ai.domain.*

abstract class SubscriptionPaywallContentState
constructor(
    val tiers: List<SubscriptionTier>,
    val plans: List<SubscriptionPlan>,
    val selectedType: SubscriptionType,
    val selectedPlanID: String?,
    val isAutoRenewing: Boolean = true,
) : SubscriptionPaywallStateInterface {
    constructor(
        content: SubscriptionPaywallContentState,
    ) : this(
        content.tiers,
        content.plans,
        content.selectedType,
        content.selectedPlanID,
        content.isAutoRenewing,
    )

    val selectedTier: SubscriptionTier?
        get() = tiers.firstOrNull { it.id == selectedType }

    val displayedPlans: List<SubscriptionPlan>
        get() = plans.filter { it.type == selectedType }

    val selectedPlan: SubscriptionPlan?
        get() = displayedPlans.firstOrNull { it.id == selectedPlanID }

    override fun equals(
        other: Any?,
    ): Boolean =
        other is SubscriptionPaywallContentState &&
            javaClass == other.javaClass &&
            tiers == other.tiers &&
            plans == other.plans &&
            selectedType == other.selectedType &&
            selectedPlanID == other.selectedPlanID &&
            isAutoRenewing == other.isAutoRenewing

    override fun hashCode(): Int =
        listOf(
                javaClass,
                tiers,
                plans,
                selectedType,
                selectedPlanID,
                isAutoRenewing,
            )
            .hashCode()
}
