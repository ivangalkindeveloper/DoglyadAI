package com.medical.doglyad.ai.utility.review

import android.content.Context
import com.medical.doglyad.ai.utility.store.StoreFactory
import com.medical.doglyad.ai.utility.store.StoreType

class StoreReviewFactory
constructor(
    private val context: Context,
    private val storeFactory: StoreFactory =
        StoreFactory(
            context,
        ),
) {
    fun make(): StoreReviewInterface? =
        when (storeFactory.make()) {
            StoreType.ruStore ->
                RuStoreReview(
                    context,
                )
            StoreType.googlePlay ->
                GooglePlayReview(
                    context,
                )
            null -> null
        }
}
