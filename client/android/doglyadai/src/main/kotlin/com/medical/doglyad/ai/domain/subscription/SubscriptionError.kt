package com.medical.doglyad.ai.domain

class SubscriptionError
private constructor(
    val code: Code,
) :
    IllegalStateException(
        code.name,
    ) {
    enum class Code {
        offeringsUnavailable,
        unverifiedTransaction,
        purchasePending,
    }

    companion object {
        val offeringsUnavailable: SubscriptionError
            get() =
                SubscriptionError(
                    Code.offeringsUnavailable,
                )

        val unverifiedTransaction: SubscriptionError
            get() =
                SubscriptionError(
                    Code.unverifiedTransaction,
                )

        val purchasePending: SubscriptionError
            get() =
                SubscriptionError(
                    Code.purchasePending,
                )
    }
}
