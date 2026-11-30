package com.medical.doglyad.ai.core.initialization

import android.content.Context
import com.medical.doglyad.ai.application.analytics.AnalyticsManager
import com.medical.doglyad.ai.application.l10n.L10N
import com.medical.doglyad.ai.application.manager.ConnectionManagerInterface
import com.medical.doglyad.ai.application.router.ScreenType
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.core.environment.EnvironmentInterface
import com.medical.doglyad.ai.database.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.network.DHttpClient
import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundModelFactory
import com.medical.doglyad.ai.repository.*
import io.ivangalkindeveloper.dependencyinitializer.DIProcess
import kotlinx.serialization.json.Json

class InitializationProcess
constructor(
    internal val context: Context,
    internal val openCheckout: suspend (String) -> Boolean,
    internal val requestPermission:
        suspend (String) -> Boolean,
) : DIProcess<DependencyContainer> {
    internal val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }
    internal val preferredLanguageIdentifiers =
        context.resources.configuration.locales
            .toLanguageTags()
            .split(
                ',',
            )
    internal var analytics: AnalyticsManager? = null
    internal lateinit var environment: EnvironmentInterface
    internal var connectionManager: ConnectionManagerInterface? = null
    internal lateinit var permissionManager:
        com.medical.doglyad.ai.application.manager.PermissionManagerInterface
    internal lateinit var mockFactory: com.medical.doglyad.ai.utility.mock.MockFactoryInterface
    internal lateinit var database: DDatabaseInterface
    internal lateinit var securityDatabase: DSecurityDatabaseInterface
    internal lateinit var httpClient: DHttpClient
    internal lateinit var sharedRepository: SharedRepositoryInterface
    internal lateinit var userSettingsRepository: UserSettingsRepositoryInterface
    internal lateinit var settingsAIRepository: SettingsAIRepositoryInterface
    internal lateinit var ultrasoundReportRepository: UltrasoundReportRepositoryInterface
    internal lateinit var ultrasoundDraftRepository: UltrasoundDraftRepositoryInterface
    internal lateinit var templateRepository: TemplateRepositoryInterface
    internal lateinit var subscriptionBackendRepository: SubscriptionBackendRepositoryInterface
    internal lateinit var subscriptionRepositoryFactory: SubscriptionRepositoryFactoryInterface
    internal lateinit var applicationConfig: ApplicationConfig
    internal lateinit var language: Language
    internal lateinit var l10n: L10N
    internal lateinit var ultrasoundExaminationTypeGroups: List<UltrasoundExaminationTypeGroup>
    internal lateinit var ultrasoundExaminationTypesById: Map<String, UltrasoundExaminationType>
    internal lateinit var ultrasoundExaminationTypeDefault: UltrasoundExaminationType
    internal lateinit var ultrasoundExaminationNeuralModels: List<UltrasoundExaminationNeuralModel>
    internal lateinit var ultrasoundExaminationNeuralModelsById:
        Map<String, UltrasoundExaminationNeuralModel>
    internal lateinit var ultrasoundExaminationNeuralModelDefault: UltrasoundExaminationNeuralModel
    internal lateinit var examinationNeuralModelFactory: DNeuralUltrasoundModelFactory
    internal var initialUltrasoundReportsCount = 0
    internal lateinit var initialUserSettings: UserSettings
    internal lateinit var initialSettingsAI: SettingsAI
    internal var initialSubscriptionStatus: SubscriptionStatus? = null
    internal lateinit var initialRoute: ScreenType
    internal lateinit var version: String

    override val toContainer: DependencyContainer
        get() =
            DependencyContainer(
                securityDatabase = securityDatabase,
                json = json,
                environment = environment,
                mockFactory = mockFactory,
                sharedRepository = sharedRepository,
                ultrasoundReportRepository =
                    ultrasoundReportRepository,
                ultrasoundDraftRepository =
                    ultrasoundDraftRepository,
                templateRepository = templateRepository,
                settingsAIRepository = settingsAIRepository,
                userSettingsRepository =
                    userSettingsRepository,
                subscriptionBackendRepository =
                    subscriptionBackendRepository,
                subscriptionRepositoryFactory =
                    subscriptionRepositoryFactory,
                examinationNeuralModelFactory =
                    examinationNeuralModelFactory,
                applicationConfig = applicationConfig,
                language = language,
                l10n = l10n,
                ultrasoundExaminationTypeGroups =
                    ultrasoundExaminationTypeGroups,
                ultrasoundExaminationTypesById =
                    ultrasoundExaminationTypesById,
                ultrasoundExaminationTypeDefault =
                    ultrasoundExaminationTypeDefault,
                ultrasoundExaminationNeuralModels =
                    ultrasoundExaminationNeuralModels,
                ultrasoundExaminationNeuralModelsById =
                    ultrasoundExaminationNeuralModelsById,
                ultrasoundExaminationNeuralModelDefault =
                    ultrasoundExaminationNeuralModelDefault,
                initialSettingsAI = initialSettingsAI,
                initialUserSettings = initialUserSettings,
                initialSubscriptionStatus =
                    initialSubscriptionStatus,
                analytics =
                    checkNotNull(
                        analytics,
                    ),
                connectionManager =
                    checkNotNull(
                        connectionManager,
                    ),
                permissionManager = permissionManager,
                initialRoute = initialRoute,
                version = version,
            )

    companion object
}
