package com.medical.doglyad.ai.utility.review

import androidx.activity.ComponentActivity

interface StoreReviewInterface {
    suspend fun requestReview(
        activity: ComponentActivity,
    )
}
