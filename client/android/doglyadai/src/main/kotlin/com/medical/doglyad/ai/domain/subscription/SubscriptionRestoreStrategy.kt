package com.medical.doglyad.ai.domain

sealed class SubscriptionRestoreStrategy protected constructor() {
    data class Completed
    constructor(
        val isOwnerChanged: Boolean,
    ) : SubscriptionRestoreStrategy()

    data object RecoveryKeyRequired : SubscriptionRestoreStrategy()
}
