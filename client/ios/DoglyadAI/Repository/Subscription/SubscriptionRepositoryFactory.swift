import DoglyadAIDatabase

@MainActor
final class SubscriptionRepositoryFactory: SubscriptionRepositoryFactoryProtocol {
    private let backend: SubscriptionBackendRepositoryProtocol
    private let securityDatabase: DSecurityDatabaseProtocol
    private let getStorefrontCountryCode: () async -> String?

    init(
        backend: SubscriptionBackendRepositoryProtocol,
        securityDatabase: DSecurityDatabaseProtocol,
        getStorefrontCountryCode: @escaping () async -> String?,
    ) {
        self.backend = backend
        self.securityDatabase = securityDatabase
        self.getStorefrontCountryCode = getStorefrontCountryCode
    }

    func make() async -> SubscriptionRepositoryProtocol {
        let countryCode = await getStorefrontCountryCode()
        return countryCode == "RUS"
            ? SubscriptionRobokassaRepository(
                backend: backend,
                securityDatabase: securityDatabase,
            )
            : SubscriptionStoreKitRepository(
                backend: backend,
            )
    }
}
