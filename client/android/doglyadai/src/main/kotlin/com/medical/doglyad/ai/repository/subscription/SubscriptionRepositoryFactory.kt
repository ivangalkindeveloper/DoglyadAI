package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.database.DSecurityDatabaseInterface
import kotlinx.serialization.json.Json

class SubscriptionRepositoryFactory
constructor(
    private val backend:
        SubscriptionBackendRepositoryInterface,
    private val securityDatabase: DSecurityDatabaseInterface,
    private val json: Json,
    private val openCheckout: suspend (String) -> Boolean,
) : SubscriptionRepositoryFactoryInterface {
    override suspend fun make(): SubscriptionRepositoryInterface =
        SubscriptionRobokassaRepository(
            backend,
            securityDatabase,
            json,
            openCheckout,
        )
}
