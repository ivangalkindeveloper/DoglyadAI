package com.medical.doglyad.ai.module.subscriptionmanage

data class SubscriptionManageErrorState
constructor(
    val previousState: SubscriptionManageSuccessState? =
        null,
    val errorDescription: String,
) : SubscriptionManageStateInterface
