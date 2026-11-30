package com.medical.doglyad.ai.database

interface DDatabaseOnBoardingInterface {
    suspend fun getOnBoardingCompleted(): Boolean

    suspend fun setOnBoardingCompleted(
        isCompleted: Boolean,
    )
}
