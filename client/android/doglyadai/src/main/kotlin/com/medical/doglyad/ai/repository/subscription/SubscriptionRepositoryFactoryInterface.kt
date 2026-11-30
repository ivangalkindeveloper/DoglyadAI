package com.medical.doglyad.ai.repository

interface SubscriptionRepositoryFactoryInterface {
    suspend fun make(): SubscriptionRepositoryInterface
}
