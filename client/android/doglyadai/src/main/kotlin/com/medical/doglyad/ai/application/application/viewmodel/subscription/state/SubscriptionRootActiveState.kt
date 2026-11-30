package com.medical.doglyad.ai.application.viewmodel.subscription

import com.medical.doglyad.ai.domain.SubscriptionStatus

data class SubscriptionRootActiveState
constructor(
    val status: SubscriptionStatus,
) : SubscriptionRootStateInterface
