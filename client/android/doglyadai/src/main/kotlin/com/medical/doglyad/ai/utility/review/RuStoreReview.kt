package com.medical.doglyad.ai.utility.review

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import com.medical.doglyad.ai.utility.extension.awaitResult
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import ru.rustore.sdk.review.RuStoreReviewManagerFactory

class RuStoreReview
constructor(
    private val context: Context,
) : StoreReviewInterface {
    override suspend fun requestReview(
        activity: ComponentActivity,
    ) {
        currentCoroutineContext().ensureActive()
        val manager =
            RuStoreReviewManagerFactory.create(
                context,
            )
        val info = manager.requestReviewFlow().awaitResult()
        currentCoroutineContext().ensureActive()
        if (
            !activity.lifecycle.currentState.isAtLeast(
                Lifecycle.State.RESUMED,
            )
        )
            return
        manager
            .launchReviewFlow(
                info,
            )
            .awaitResult()
    }
}
