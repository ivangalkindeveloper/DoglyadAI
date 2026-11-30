import DoglyadAIDatabase
import DoglyadAINetwork
import DoglyadAINeuralModel
import Router
import SwiftData
import SwiftUI

final class DependencyContainer: ObservableObject {
    let securityDatabase: DSecurityDatabaseProtocol
    let analytics: AnalyticsManager
    let environment: EnvironmentProtocol
    let connectionManager: ConnectionManagerProtocol
    let permissionManager: PermissionManagerProtocol
    let mockFactory: MockFactoryProtocol
    let sharedRepository: SharedRepositoryProtocol
    let userSettingsRepository: UserSettingsRepositoryProtocol
    let settingsAIRepository: SettingsAIRepositoryProtocol
    let ultrasoundReportRepository: UltrasoundReportRepositoryProtocol
    let ultrasoundDraftRepository: UltrasoundDraftRepositoryProtocol
    let templateRepository: TemplateRepositoryProtocol
    let subscriptionBackendRepository: SubscriptionBackendRepositoryProtocol
    let subscriptionStoreKitRepository: SubscriptionRepositoryProtocol
    let subscriptionRepositoryFactory: SubscriptionRepositoryFactoryProtocol
    let applicationConfig: ApplicationConfig
    let language: Language
    let l10n: L10N
    let examinationNeuralModelFactory: DNeuralUltrasoundModelFactory
    let ultrasoundExaminationTypeGroups: [UltrasoundExaminationTypeGroup]
    let ultrasoundExaminationTypesById: [String: UltrasoundExaminationType]
    let ultrasoundExaminationTypeDefault: UltrasoundExaminationType
    let ultrasoundExaminationNeuralModels: [UltrasoundExaminationNeuralModel]
    let ultrasoundExaminationNeuralModelsById: [String: UltrasoundExaminationNeuralModel]
    let ultrasoundExaminationNeuralModelDefault: UltrasoundExaminationNeuralModel
    let initialUserSettings: UserSettings
    let initialSettingsAI: SettingsAI
    let initialSubscriptionStatus: SubscriptionStatus?
    let initialRoute: RouteScreen<ScreenType>
    let version: String

    init(
        securityDatabase: DSecurityDatabaseProtocol,
        analytics: AnalyticsManager,
        environment: EnvironmentProtocol,
        connectionManager: ConnectionManagerProtocol,
        permissionManager: PermissionManagerProtocol,
        mockFactory: MockFactoryProtocol,
        sharedRepository: SharedRepositoryProtocol,
        userSettingsRepository: UserSettingsRepositoryProtocol,
        settingsAIRepository: SettingsAIRepositoryProtocol,
        ultrasoundReportRepository: UltrasoundReportRepositoryProtocol,
        ultrasoundDraftRepository: UltrasoundDraftRepositoryProtocol,
        templateRepository: TemplateRepositoryProtocol,
        subscriptionBackendRepository: SubscriptionBackendRepositoryProtocol,
        subscriptionStoreKitRepository: SubscriptionRepositoryProtocol,
        subscriptionRepositoryFactory: SubscriptionRepositoryFactoryProtocol,
        applicationConfig: ApplicationConfig,
        language: Language,
        l10n: L10N,
        examinationNeuralModelFactory: DNeuralUltrasoundModelFactory,
        ultrasoundExaminationTypeGroups: [UltrasoundExaminationTypeGroup],
        ultrasoundExaminationTypesById: [String: UltrasoundExaminationType],
        ultrasoundExaminationTypeDefault: UltrasoundExaminationType,
        ultrasoundExaminationNeuralModels: [UltrasoundExaminationNeuralModel],
        ultrasoundExaminationNeuralModelsById: [String: UltrasoundExaminationNeuralModel],
        ultrasoundExaminationNeuralModelDefault: UltrasoundExaminationNeuralModel,
        initialUserSettings: UserSettings = .initial,
        initialSettingsAI: SettingsAI? = nil,
        initialSubscriptionStatus: SubscriptionStatus?,
        initialRoute: RouteScreen<ScreenType>,
        version: String,
    ) {
        self.securityDatabase = securityDatabase
        self.analytics = analytics
        self.environment = environment
        self.connectionManager = connectionManager
        self.permissionManager = permissionManager
        self.mockFactory = mockFactory
        self.sharedRepository = sharedRepository
        self.userSettingsRepository = userSettingsRepository
        self.settingsAIRepository = settingsAIRepository
        self.ultrasoundReportRepository = ultrasoundReportRepository
        self.ultrasoundDraftRepository = ultrasoundDraftRepository
        self.templateRepository = templateRepository
        self.subscriptionBackendRepository = subscriptionBackendRepository
        self.subscriptionStoreKitRepository = subscriptionStoreKitRepository
        self.subscriptionRepositoryFactory = subscriptionRepositoryFactory
        self.applicationConfig = applicationConfig
        self.language = language
        self.l10n = l10n
        self.examinationNeuralModelFactory = examinationNeuralModelFactory
        self.ultrasoundExaminationTypeGroups = ultrasoundExaminationTypeGroups
        self.ultrasoundExaminationTypesById = ultrasoundExaminationTypesById
        self.ultrasoundExaminationTypeDefault = ultrasoundExaminationTypeDefault
        self.ultrasoundExaminationNeuralModels = ultrasoundExaminationNeuralModels
        self.ultrasoundExaminationNeuralModelsById = ultrasoundExaminationNeuralModelsById
        self.ultrasoundExaminationNeuralModelDefault = ultrasoundExaminationNeuralModelDefault
        self.initialUserSettings = initialUserSettings
        self.initialSettingsAI = initialSettingsAI ?? SettingsAI(
            selectedNeuralModelId: ultrasoundExaminationNeuralModelDefault.id,
            isMarkdown: false,
            temperature: applicationConfig.ultrasound.neuralModel.temperature,
            maxTokens: applicationConfig.ultrasound.neuralModel.maxTokens,
        )
        self.initialSubscriptionStatus = initialSubscriptionStatus
        self.initialRoute = initialRoute
        self.version = version
    }

    #if DEBUG
        @MainActor
        static var previewable: DependencyContainer {
            makePreviewable(
                l10n: L10NPreviewFactory.make(),
            )
        }
    #endif

    func getUltrasoundExaminationTypeById(
        id: String,
    ) -> UltrasoundExaminationType? {
        ultrasoundExaminationTypesById[
            id,
        ]
    }

    func getUltrasoundExaminationNeuralModelById(
        id: String,
    ) -> UltrasoundExaminationNeuralModel? {
        ultrasoundExaminationNeuralModelsById[
            id,
        ]
    }

    #if DEBUG
        @MainActor
        static func makePreviewable(
            l10n: L10N? = nil,
            subscriptionRepositoryFactory: SubscriptionRepositoryFactoryProtocol? = nil,
            ultrasoundExaminationTypesById: [String: UltrasoundExaminationType]? = nil,
            ultrasoundExaminationTypeGroups: [UltrasoundExaminationTypeGroup]? = nil,
            ultrasoundExaminationNeuralModels: [UltrasoundExaminationNeuralModel]? = nil,
        ) -> DependencyContainer {
            let fixtures = DevelopmentPreviewFactory.make(
                code: l10n?.locale.language.languageCode?.identifier ?? "ru",
            )
            let applicationConfig = fixtures.application
            let l10n = l10n ?? (try! L10N(
                localization: fixtures.localization,
            ))
            let ultrasoundExaminationTypeGroups = ultrasoundExaminationTypeGroups ?? fixtures.examinationTypes
            let ultrasoundExaminationNeuralModels = ultrasoundExaminationNeuralModels ?? fixtures.neuralModels

            let ultrasoundExaminationTypesById = ultrasoundExaminationTypesById ?? Dictionary(
                uniqueKeysWithValues: ultrasoundExaminationTypeGroups.flatMap(
                    \.examinationTypes,
                ).map {
                    ($0.id, $0)
                },
            )
            let environment = EnvironmentBase(
                type: .development,
                baseUrl: URL(
                    filePath: "",
                )!,
            )
            let database = try! DDatabase()
            let httpClient = DHttpClient(
                baseUrl: environment.baseUrl.absoluteString,
                baseVersionPrefix: environment.baseVersionPrefix,
            )
            let sharedRepository = SharedRepository(
                database: database,
            )
            let userSettingsRepository = UserSettingsRepository(
                database: database,
                httpClient: httpClient,
            )
            let settingsAIRepository = SettingsAIRepository(
                database: database,
            )
            let ultrasoundReportRepository = UltrasoundReportRepository(
                database: database,
                httpClient: httpClient,
            )
            let ultrasoundDraftRepository = UltrasoundDraftRepository(
                database: database,
            )
            let templateRepository = TemplateRepository(
                database: database,
                httpClient: httpClient,
            )
            let securityDatabase = DSecurityDatabase(
                service: "DoglyadAI.Preview." + UUID().uuidString,
            )
            let subscriptionBackendRepository = SubscriptionBackendRepository(
                httpClient: httpClient,
                securityDatabase: securityDatabase,
                getAcceptedLegalDocumentDate: sharedRepository.getAcceptedLegalDocumentDate,
            )
            let subscriptionStoreKitRepository = SubscriptionStoreKitRepository(
                backend: subscriptionBackendRepository,
            )
            let subscriptionRepositoryFactory = subscriptionRepositoryFactory ?? SubscriptionRepositoryFactory(
                backend: subscriptionBackendRepository,
                securityDatabase: securityDatabase,
                getStorefrontCountryCode: {
                    nil
                },
            )
            let language = Language(
                localeConfig: applicationConfig.locale,
                preferredLanguageIdentifiers: [l10n.locale.identifier],
            )

            return DependencyContainer(
                securityDatabase: securityDatabase,
                analytics: AnalyticsManager(
                    isEnabled: false,
                ),
                environment: environment,
                connectionManager: ConnectionManager(),
                permissionManager: PermissionManager(),
                mockFactory: DefaultMockFactory(),
                sharedRepository: sharedRepository,
                userSettingsRepository: userSettingsRepository,
                settingsAIRepository: settingsAIRepository,
                ultrasoundReportRepository: ultrasoundReportRepository,
                ultrasoundDraftRepository: ultrasoundDraftRepository,
                templateRepository: templateRepository,
                subscriptionBackendRepository: subscriptionBackendRepository,
                subscriptionStoreKitRepository: subscriptionStoreKitRepository,
                subscriptionRepositoryFactory: subscriptionRepositoryFactory,
                applicationConfig: applicationConfig,
                language: language,
                l10n: l10n,
                examinationNeuralModelFactory: DNeuralUltrasoundModelFactory(
                    locale: language.currentLocale,
                    proposalPrompt: applicationConfig.ultrasound.examinationNeuralModel.proposalPrompt,
                    parameters: DNeuralGenerationParameters(
                        temperature: applicationConfig.ultrasound.examinationNeuralModel.temperature,
                        maxTokens: applicationConfig.ultrasound.examinationNeuralModel.maxTokens,
                        maxContextTokens: applicationConfig.ultrasound.examinationNeuralModel.maxContextTokens,
                    ),
                    parseTranscript: ultrasoundReportRepository.parseTranscript,
                ),
                ultrasoundExaminationTypeGroups: ultrasoundExaminationTypeGroups,
                ultrasoundExaminationTypesById: ultrasoundExaminationTypesById,
                ultrasoundExaminationTypeDefault: ultrasoundExaminationTypeGroups.first?.examinationTypes.first ?? .init(
                    id: "",
                    title: "",
                    contextualStrings: [],
                ),
                ultrasoundExaminationNeuralModels: ultrasoundExaminationNeuralModels,
                ultrasoundExaminationNeuralModelsById: Dictionary(
                    uniqueKeysWithValues: ultrasoundExaminationNeuralModels.map {
                        ($0.id, $0)
                    },
                ),
                ultrasoundExaminationNeuralModelDefault: ultrasoundExaminationNeuralModels.first ?? .init(
                    id: "",
                    title: "",
                    format: "BF16",
                    entitlement: .base,
                    accessibility: .available,
                    contextLength: 0,
                    description: "",
                ),
                initialSubscriptionStatus: nil,
                initialRoute: RouteScreen(
                    type: .onBoarding,
                ),
                version: "1.0.0",
            )
        }
    #endif
}
