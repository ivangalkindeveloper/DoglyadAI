package com.medical.doglyad.ai.utility.review

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import com.google.android.play.core.review.ReviewManagerFactory
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.tasks.await

class GooglePlayReview
constructor(
    private val context: Context,
) : StoreReviewInterface {
    override suspend fun requestReview(
        activity: ComponentActivity,
    ) {
        currentCoroutineContext().ensureActive()
        val manager =
            ReviewManagerFactory.create(
                context,
            )
        val info = manager.requestReviewFlow().await()
        currentCoroutineContext().ensureActive()
        if (
            !activity.lifecycle.currentState.isAtLeast(
                Lifecycle.State.RESUMED,
            )
        )
            return
        manager
            .launchReviewFlow(
                activity,
                info,
            )
            .await()
    }
}
