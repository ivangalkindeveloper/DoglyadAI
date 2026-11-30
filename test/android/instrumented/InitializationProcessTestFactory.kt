package com.medical.doglyad.ai.tests

import android.content.Context
import com.medical.doglyad.ai.core.environment.*
import com.medical.doglyad.ai.core.initialization.InitializationProcess

class InitializationProcessTestFactory
constructor(
    private val context: Context,
    private val fixture: AndroidTestModuleFactory,
) {
    fun make(): InitializationProcess =
        InitializationProcess(
                context,
                {
                    error(
                        "No checkout during offline initialization",
                    )
                },
                {
                    error(
                        "No native permission request during offline initialization",
                    )
                },
            )
            .also { process ->
                val container = fixture.container
                process.analytics = container.analytics
                process.environment =
                    EnvironmentBase(
                        EnvironmentType.development,
                        "https://fixture.invalid",
                    )
                process.connectionManager = container.connectionManager
                process.permissionManager = container.permissionManager
                process.mockFactory = container.mockFactory
                process.database = fixture.database
                process.securityDatabase = container.securityDatabase
                process.httpClient = fixture.http
                process.sharedRepository = container.sharedRepository
                process.userSettingsRepository = container.userSettingsRepository
                process.settingsAIRepository = container.settingsAIRepository
                process.ultrasoundReportRepository = container.ultrasoundReportRepository
                process.ultrasoundDraftRepository = container.ultrasoundDraftRepository
                process.templateRepository = container.templateRepository
                process.subscriptionBackendRepository = container.subscriptionBackendRepository
                process.subscriptionRepositoryFactory = container.subscriptionRepositoryFactory
                process.applicationConfig = container.applicationConfig
                process.language = container.language
                process.l10n = container.l10n
                process.ultrasoundExaminationTypeGroups = container.ultrasoundExaminationTypeGroups
                process.ultrasoundExaminationTypesById = container.ultrasoundExaminationTypesById
                process.ultrasoundExaminationTypeDefault =
                    container.ultrasoundExaminationTypesById.values.first()
                process.ultrasoundExaminationNeuralModels =
                    container.ultrasoundExaminationNeuralModels
                process.ultrasoundExaminationNeuralModelsById =
                    container.ultrasoundExaminationNeuralModels.associateBy { it.id }
                process.ultrasoundExaminationNeuralModelDefault =
                    container.ultrasoundExaminationNeuralModels.first()
                process.examinationNeuralModelFactory = container.examinationNeuralModelFactory
                process.initialSettingsAI = container.initialSettingsAI
                process.initialUserSettings = container.initialUserSettings
                process.initialSubscriptionStatus = container.initialSubscriptionStatus
                process.initialRoute = container.initialRoute
                process.version = "1.0.0"
            }
}
