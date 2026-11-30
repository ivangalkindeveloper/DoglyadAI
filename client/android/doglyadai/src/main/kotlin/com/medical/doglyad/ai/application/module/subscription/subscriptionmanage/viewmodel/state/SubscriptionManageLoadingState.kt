package com.medical.doglyad.ai.module.subscriptionmanage

abstract class SubscriptionManageLoadingState
constructor(
    val previousState: SubscriptionManageSuccessState? = null,
) : SubscriptionManageStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean =
        other is SubscriptionManageLoadingState &&
            javaClass == other.javaClass &&
            previousState == other.previousState

    override fun hashCode(): Int = 31 * javaClass.hashCode() + (previousState?.hashCode() ?: 0)
}
