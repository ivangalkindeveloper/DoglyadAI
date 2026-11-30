import DependencyInitializer
import DoglyadAIDatabase
import DoglyadAINetwork
import DoglyadAINeuralModel
import Foundation
import Router

@MainActor
final class InitializationProcess: DependencyInitializationProcess {
    var analytics: AnalyticsManager?
    var environment: EnvironmentProtocol?
    var connectionManager: ConnectionManagerProtocol?
    var permissionManager: PermissionManagerProtocol?
    var mockFactory: MockFactoryProtocol?
    var database: DDatabase?
    var securityDatabase: DSecurityDatabaseProtocol?
    var httpClient: DHttpClientProtocol?
    var sharedRepository: SharedRepositoryProtocol?
    var userSettingsRepository: UserSettingsRepositoryProtocol?
    var settingsAIRepository: SettingsAIRepositoryProtocol?
    var ultrasoundReportRepository: UltrasoundReportRepositoryProtocol?
    var ultrasoundDraftRepository: UltrasoundDraftRepositoryProtocol?
    var templateRepository: TemplateRepositoryProtocol?
    var subscriptionBackendRepository: SubscriptionBackendRepositoryProtocol?
    var subscriptionStoreKitRepository: SubscriptionRepositoryProtocol?
    var subscriptionRepositoryFactory: SubscriptionRepositoryFactoryProtocol?
    var applicationConfig: ApplicationConfig?
    var language: Language?
    var l10n: L10N?
    var ultrasoundExaminationTypeGroups: [UltrasoundExaminationTypeGroup]?
    var ultrasoundExaminationTypesById: [String: UltrasoundExaminationType]?
    var ultrasoundExaminationTypeDefault: UltrasoundExaminationType?
    var ultrasoundExaminationNeuralModels: [UltrasoundExaminationNeuralModel]?
    var ultrasoundExaminationNeuralModelsById: [String: UltrasoundExaminationNeuralModel]?
    var ultrasoundExaminationNeuralModelDefault: UltrasoundExaminationNeuralModel?
    var examinationNeuralModelFactory: DNeuralUltrasoundModelFactory?
    var initialUltrasoundReportsCount: Int?
    var initialUserSettings: UserSettings?
    var initialSettingsAI: SettingsAI?
    var initialSubscriptionStatus: SubscriptionStatus?
    var initialRoute: RouteScreen<ScreenType>?
    var version: String?

    init() {}

    var toContainer: DependencyContainer {
        #if DEBUG && DOGLYAD_REGRESSION
            RegressionRepositoryAdapters.install(
                on: self,
            )
        #endif
        return DependencyContainer(
            securityDatabase: securityDatabase!,
            analytics: analytics!,
            environment: environment!,
            connectionManager: connectionManager!,
            permissionManager: permissionManager!,
            mockFactory: mockFactory!,
            sharedRepository: sharedRepository!,
            userSettingsRepository: userSettingsRepository!,
            settingsAIRepository: settingsAIRepository!,
            ultrasoundReportRepository: ultrasoundReportRepository!,
            ultrasoundDraftRepository: ultrasoundDraftRepository!,
            templateRepository: templateRepository!,
            subscriptionBackendRepository: subscriptionBackendRepository!,
            subscriptionStoreKitRepository: subscriptionStoreKitRepository!,
            subscriptionRepositoryFactory: subscriptionRepositoryFactory!,
            applicationConfig: applicationConfig!,
            language: language!,
            l10n: l10n!,
            examinationNeuralModelFactory: examinationNeuralModelFactory!,
            ultrasoundExaminationTypeGroups: ultrasoundExaminationTypeGroups!,
            ultrasoundExaminationTypesById: ultrasoundExaminationTypesById!,
            ultrasoundExaminationTypeDefault: ultrasoundExaminationTypeDefault!,
            ultrasoundExaminationNeuralModels: ultrasoundExaminationNeuralModels!,
            ultrasoundExaminationNeuralModelsById: ultrasoundExaminationNeuralModelsById!,
            ultrasoundExaminationNeuralModelDefault: ultrasoundExaminationNeuralModelDefault!,
            initialUserSettings: initialUserSettings!,
            initialSettingsAI: initialSettingsAI!,
            initialSubscriptionStatus: initialSubscriptionStatus,
            initialRoute: initialRoute!,
            version: version!,
        )
    }

    typealias T = DependencyContainer
}
