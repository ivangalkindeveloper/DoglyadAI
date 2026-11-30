package com.medical.doglyad.ai.core

import com.medical.doglyad.ai.application.l10n.L10N
import com.medical.doglyad.ai.core.environment.EnvironmentInterface
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.repository.*
import com.medical.doglyad.ai.utility.mock.MockFactoryInterface
import kotlinx.serialization.json.Json

class DependencyContainer
constructor(
    val securityDatabase:
        com.medical.doglyad.ai.database.DSecurityDatabaseInterface,
    val analytics:
        com.medical.doglyad.ai.application.analytics.AnalyticsManager,
    val environment: EnvironmentInterface,
    val connectionManager:
        com.medical.doglyad.ai.application.manager.ConnectionManagerInterface,
    val permissionManager:
        com.medical.doglyad.ai.application.manager.PermissionManagerInterface,
    val mockFactory: MockFactoryInterface,
    val sharedRepository: SharedRepositoryInterface,
    val userSettingsRepository:
        UserSettingsRepositoryInterface,
    val settingsAIRepository: SettingsAIRepositoryInterface,
    val ultrasoundReportRepository:
        UltrasoundReportRepositoryInterface,
    val ultrasoundDraftRepository:
        UltrasoundDraftRepositoryInterface,
    val templateRepository: TemplateRepositoryInterface,
    val subscriptionBackendRepository:
        SubscriptionBackendRepositoryInterface,
    val subscriptionRepositoryFactory:
        SubscriptionRepositoryFactoryInterface,
    val applicationConfig: ApplicationConfig,
    val language: Language,
    val l10n: L10N,
    val examinationNeuralModelFactory:
        com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundModelFactory,
    val ultrasoundExaminationTypeGroups:
        List<UltrasoundExaminationTypeGroup>,
    val ultrasoundExaminationTypesById:
        Map<String, UltrasoundExaminationType>,
    val ultrasoundExaminationTypeDefault:
        UltrasoundExaminationType,
    val ultrasoundExaminationNeuralModels:
        List<UltrasoundExaminationNeuralModel>,
    val ultrasoundExaminationNeuralModelsById:
        Map<String, UltrasoundExaminationNeuralModel>,
    val ultrasoundExaminationNeuralModelDefault:
        UltrasoundExaminationNeuralModel,
    val initialUserSettings: UserSettings,
    val initialSettingsAI: SettingsAI,
    val initialSubscriptionStatus: SubscriptionStatus?,
    val initialRoute:
        com.medical.doglyad.ai.application.router.ScreenType,
    val version: String,
    val json: Json,
) {
    fun getUltrasoundExaminationTypeById(
        id: String,
    ): UltrasoundExaminationType? = ultrasoundExaminationTypesById[id]

    fun getUltrasoundExaminationNeuralModelById(
        id: String,
    ): UltrasoundExaminationNeuralModel? = ultrasoundExaminationNeuralModelsById[id]
}

val LocalDependencyContainer =
    androidx.compose.runtime.staticCompositionLocalOf<DependencyContainer> {
        error(
            "The application provides its initialized dependency container",
        )
    }
