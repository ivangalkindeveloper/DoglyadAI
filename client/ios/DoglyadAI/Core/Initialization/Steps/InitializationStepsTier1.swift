import DependencyInitializer
import DoglyadAIDatabase
import DoglyadAINetwork
import FirebaseAppCheck
import FirebaseCore
import Foundation
import StoreKit

extension InitializationProcess {
    static var stepsTier1: StepSet<InitializationProcess> {
        StepSet(
            sync: [
                SyncInitializationStep<InitializationProcess>(
                    title: "Environment",
                    run: { (process: InitializationProcess) in
                        let type = EnvironmentType(
                            rawValue: Bundle.dictionaryString(
                                key: .ENVIRONMENT,
                            ),
                        ) ?? .development
                        let baseUrlString = Bundle.dictionaryString(
                            key: .BASE_URL,
                        )
                        let baseUrl = URL(
                            string: baseUrlString,
                        )!
                        process.environment = EnvironmentBase(
                            type: type,
                            baseUrl: baseUrl,
                        )
                    },
                ),
                SyncInitializationStep<InitializationProcess>(
                    title: "Application version label",
                    run: { (process: InitializationProcess) in
                        let version = Bundle.shortVersion
                        process.version = "\(version.major).\(version.minor).\(version.patch)"
                    },
                ),
                SyncInitializationStep<InitializationProcess>(
                    title: "Manager",
                    run: { (process: InitializationProcess) in
                        process.analytics = AnalyticsManager()
                        process.connectionManager = ConnectionManager()
                        process.connectionManager?.start()
                        process.permissionManager = PermissionManager()
                        process.mockFactory = DefaultMockFactory()
                    },
                ),
                SyncInitializationStep<InitializationProcess>(
                    title: "Database",
                    run: { (process: InitializationProcess) in
                        process.database = try DDatabase()
                        process.securityDatabase = DSecurityDatabase()
                    },
                ),
                SyncInitializationStep<InitializationProcess>(
                    title: "Network",
                    run: { (process: InitializationProcess) in
                        process.httpClient = DHttpClient(
                            baseUrl: process.environment!.baseUrl.absoluteString,
                            baseVersionPrefix: process.environment!.baseVersionPrefix,
                            interceptors: [
                                DLocaleInterceptor(),
                                DAppVersionInterceptor(
                                    version: Bundle.dictionaryString(
                                        key: .CFBundleShortVersionString,
                                    ),
                                ),
                                AppCheckHttpInterceptor(),
                                BillingHttpInterceptor(
                                    baseUrl: process.environment!.baseUrl,
                                    baseVersionPrefix: process.environment!.baseVersionPrefix,
                                    securityDatabase: process.securityDatabase!,
                                ),
                            ],
                        )
                    },
                ),
                SyncInitializationStep<InitializationProcess>(
                    title: "Repository",
                    run: { (process: InitializationProcess) in
                        process.sharedRepository = SharedRepository(
                            database: process.database!,
                        )
                        process.settingsAIRepository = SettingsAIRepository(
                            database: process.database!,
                        )
                        process.ultrasoundReportRepository = UltrasoundReportRepository(
                            database: process.database!,
                            httpClient: process.httpClient!,
                        )
                        process.ultrasoundDraftRepository = UltrasoundDraftRepository(
                            database: process.database!,
                        )
                        process.templateRepository = TemplateRepository(
                            database: process.database!,
                            httpClient: process.httpClient!,
                        )
                        process.userSettingsRepository = UserSettingsRepository(
                            database: process.database!,
                            httpClient: process.httpClient!,
                        )
                    },
                ),
                SyncInitializationStep<InitializationProcess>(
                    title: "Firebase",
                    run: { (process: InitializationProcess) in
                        if FirebaseApp.app() == nil {
                            DAppCheckProviderFactory.configureDebugToken()
                            AppCheck.setAppCheckProviderFactory(
                                DAppCheckProviderFactory(),
                            )
                            FirebaseApp.configure()
                        }

                        process.analytics!.applicationOpened(
                            environment: process.environment!.type,
                            appVersion: Bundle.dictionaryString(
                                key: .CFBundleShortVersionString,
                            ),
                        )
                    },
                ),
                SyncInitializationStep<InitializationProcess>(
                    title: "Subscriptions",
                    run: { (process: InitializationProcess) in
                        let backend = SubscriptionBackendRepository(
                            httpClient: process.httpClient!,
                            securityDatabase: process.securityDatabase!,
                            getAcceptedLegalDocumentDate: process.sharedRepository!.getAcceptedLegalDocumentDate,
                        )
                        process.subscriptionBackendRepository = backend
                        process.subscriptionStoreKitRepository = SubscriptionStoreKitRepository(
                            backend: backend,
                        )
                        process.subscriptionRepositoryFactory = SubscriptionRepositoryFactory(
                            backend: backend,
                            securityDatabase: process.securityDatabase!,
                            getStorefrontCountryCode: {
                                #if DEBUG && DOGLYAD_REGRESSION
                                    "RUS"
                                #else
                                    await Storefront.current?.countryCode
                                #endif
                            },
                        )
                    },
                ),
                SyncInitializationStep<InitializationProcess>(
                    title: "Internet connection",
                    run: { (process: InitializationProcess) in
                        let isConnected = process.connectionManager!.isConnected
                        if !isConnected {
                            throw InitializationError.noInternetConnection
                        }
                    },
                ),
            ],
        )
    }
}
