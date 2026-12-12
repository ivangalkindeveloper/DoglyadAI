package com.medical.doglyad.ai.utility.mock

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.database.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.network.DHttpClient
import com.medical.doglyad.ai.repository.*
import com.medical.doglyad.ai.ui.DMessager
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.json.*

class ModulePreviewFactory
constructor(
    context: Context,
    code: String = "ru",
    userEmail: String? = null,
) {
    val localizedContext: Context =
        context.createConfigurationContext(
            android.content.res
                .Configuration(
                    context.resources.configuration,
                )
                .apply {
                    setLocale(
                        java.util.Locale.forLanguageTag(
                            code,
                        ),
                    )
                },
        )
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val development =
        json
            .parseToJsonElement(
                context.assets
                    .open(
                        "$code.json",
                    )
                    .bufferedReader()
                    .use { it.readText() },
            )
            .jsonObject
    val application =
        json.decodeFromJsonElement<ApplicationConfig>(
            development.getValue(
                "application",
            ),
        )
    val l10n =
        L10N(
            json.decodeFromJsonElement(
                development.getValue(
                    "localization",
                ),
            ),
        )
    private val examinationTypeGroups =
        json.decodeFromJsonElement<
            List<UltrasoundExaminationTypeGroup>
        >(
            development.getValue(
                "examinationTypes",
            ),
        )
    private val neuralModels =
        json.decodeFromJsonElement<
            List<UltrasoundExaminationNeuralModel>
        >(
            development.getValue(
                "neuralModels",
            ),
        )
    val examinationType =
        examinationTypeGroups.flatMap { it.examinationTypes }.first { it.id == "thyroidGland" }
    val neuralModel = neuralModels.first { it.id == "google/medgemma-2-E4B-it" }
    val readyMadeTemplates =
        json.decodeFromJsonElement<
            List<UltrasoundExaminationReadyMadeTemplate>
        >(
            development.getValue(
                "readyMadeTemplates",
            ),
        )
    val templates =
        readyMadeTemplates.map { template ->
            UltrasoundExaminationTemplate(
                id = "preview-template-${template.id}",
                ultrasoundExaminationType =
                    examinationTypeGroups
                        .flatMap { it.examinationTypes }
                        .first {
                            it.id == template.examinationType
                        },
                name = template.title,
                content = template.content,
            )
        }
    val template = templates.first { it.ultrasoundExaminationType.id == examinationType.id }
    val photos =
        listOf(
            makePhoto(
                1,
            ),
        )
    private val draft =
        UltrasoundExaminationDraftForm(
            "PREVIEW-001",
            "Тестовый пациент",
            PatientGender.female,
            "1990-01-01",
            "168",
            "62",
            "Нет",
            UltrasoundExaminationReportPreviewFactory
                .description,
            true,
        )
    val subscription =
        SubscriptionStatus(
            planId = "pro_monthly",
            type = SubscriptionType.pro,
            entitlement =
                application.entitlements.getValue(
                    SubscriptionType.pro,
                ),
            source = SubscriptionSource.robokassa,
            expiresAt = "2026-12-01T12:00:00Z",
            isAutoRenewing = true,
            availableCountPerDay =
                application.entitlements
                    .getValue(
                        SubscriptionType.pro,
                    )
                    .requestCountPerDay - 3,
        )
    private val database =
        DDatabase(
            PreviewKeyValueStore(),
        )
    private val security =
        DSecurityDatabase(
            PreviewKeyValueStore(),
        )
    private val http =
        DHttpClient(
            "https://preview.invalid",
            "/v1",
            interceptors =
                listOf(
                    com.medical.doglyad.ai.utility.appcheck
                        .AppCheckHttpInterceptor(
                            {
                            error(
                                "HTTP is forbidden in previews",
                            )
                        },
                            ),
                    com.medical.doglyad.ai.network
                        .DLocaleInterceptor(
                            listOf(
                                code,
                            ),
                        ),
                ),
            json = json,
        )
    private val shared =
        SharedRepository(
            database,
        )
    private val settings =
        SettingsAI(
            TranscriberType.speechRecognizer,
            TranscriptParserType.server,
            neuralModel.id,
            false,
            application.ultrasound.neuralModel.temperature,
            application.ultrasound.neuralModel.maxTokens,
        )
    private val userSettings =
        UserSettings(
            userEmail,
            true,
            true,
            true,
            true,
            true,
        )
    private val billing =
        SubscriptionBackendRepository(
            http,
            security,
            shared::getAcceptedLegalDocumentDate,
            json,
        )
    val container =
        DependencyContainer(
            securityDatabase = security,
            json = json,
            environment =
                com.medical.doglyad.ai.core.environment
                    .EnvironmentBase(
                        com.medical.doglyad.ai.core.environment.EnvironmentType
                            .development,
                        "https://preview.invalid",
                    ),
            mockFactory =
                com.medical.doglyad.ai.utility.mock
                    .DefaultMockFactory(),
            version = "1.0.0",
            ultrasoundExaminationTypesById =
                examinationTypeGroups
                    .flatMap { it.examinationTypes }
                    .associateBy { it.id },
            ultrasoundExaminationTypeDefault =
                examinationTypeGroups
                    .first()
                    .examinationTypes
                    .first(),
            ultrasoundExaminationNeuralModelsById =
                neuralModels.associateBy { it.id },
            ultrasoundExaminationNeuralModelDefault =
                neuralModels.first(),
            sharedRepository = shared,
            ultrasoundReportRepository =
                UltrasoundReportRepository(
                    database,
                    http,
                    json,
                ),
            ultrasoundDraftRepository =
                UltrasoundDraftRepository(
                    database,
                ),
            templateRepository =
                TemplateRepository(
                    database,
                    http,
                    json,
                ),
            settingsAIRepository =
                SettingsAIRepository(
                    database,
                    json,
                ),
            userSettingsRepository =
                UserSettingsRepository(
                    database,
                    http,
                    json,
                ),
            subscriptionBackendRepository = billing,
            subscriptionRepositoryFactory =
                SubscriptionRepositoryFactory(
                    billing,
                    security,
                    json,
                ) {
                    error(
                        "No checkout in previews",
                    )
                },
            examinationNeuralModelFactory =
                com.medical.doglyad.ai.neuralmodel
                    .DNeuralUltrasoundModelFactory(
                        proposalPrompt =
                            application.ultrasound.examinationNeuralModel
                                .proposalPrompt,
                        parameters =
                            com.medical.doglyad.ai.neuralmodel
                                .DNeuralGenerationParameters(
                                    application.ultrasound.examinationNeuralModel
                                        .temperature,
                                    application.ultrasound.examinationNeuralModel
                                        .maxTokens,
                                    application.ultrasound.examinationNeuralModel
                                        .maxContextTokens,
                                ),
                        parseTranscript = { _, _, _ ->
                            error(
                                "Neural parsing is forbidden in previews",
                            )
                        },
                    ),
            applicationConfig = application,
            language =
                Language(
                    application.locale,
                    listOf(
                        code,
                    ),
                ),
            l10n = l10n,
            ultrasoundExaminationTypeGroups =
                examinationTypeGroups,
            ultrasoundExaminationNeuralModels = neuralModels,
            initialSettingsAI = settings,
            initialUserSettings = userSettings,
            initialSubscriptionStatus = subscription,
            analytics =
                com.medical.doglyad.ai.application.analytics
                    .AnalyticsManager(
                        isEnabled = false,
                    ),
            connectionManager =
                com.medical.doglyad.ai.application.manager
                    .ConnectionManager(
                        context,
                    ),
            permissionManager =
                com.medical.doglyad.ai.application.manager
                    .PermissionManager(
                        context,
                    ) {
                        false
                    },
            initialRoute = ScreenType.scan,
        )
    val ultrasound =
        com.medical.doglyad.ai.application.viewmodel.ultrasound
            .UltrasoundRootViewModel(
                container,
            )
    val router: DRouter =
        Router(
            RouteScreen(
                ScreenType.scan,
            ),
        )
    val messager: DMessager = DMessager()
    val getSettingsAI: () -> SettingsAI = { ultrasound.storedSettingsAI }
    val getNeuralModel: () -> UltrasoundExaminationNeuralModel = { ultrasound.neuralModel }
    val onNeuralModelSelected: suspend (UltrasoundExaminationNeuralModel) -> Unit =
        ultrasound::saveNeuralModel
    private val onSettingsSaved:
        suspend (TranscriberType, TranscriptParserType, Boolean, Double?, Int?) -> Unit =
        ultrasound::saveSettingsAI
    val getUserSettings: () -> UserSettings = { ultrasound.storedUserSettings }
    private val onUserSettingsSaved: suspend (String?, Boolean, Boolean, Boolean, Boolean) -> Unit =
        ultrasound::saveUserSettings
    private val onNeedPatientConsentSaved: suspend (Boolean) -> Unit =
        ultrasound::saveIsNeedPatientConsent
    val onTemplateSaved: suspend (UltrasoundExaminationTemplate, () -> Unit) -> Unit =
        ultrasound::saveTemplate
    val onTemplateDeleted: suspend (String, () -> Unit) -> Unit = ultrasound::deleteTemplate
    val getSubscriptionStatus: () -> SubscriptionStatus? = { subscription }
    val observeSubscriptionStatus: () -> kotlinx.coroutines.flow.Flow<SubscriptionStatus?> = {
        MutableStateFlow(
            subscription,
        )
    }
    val onSubscriptionStatusUpdated: (SubscriptionStatus?) -> Unit = {
        error(
            "No access changes in fixed previews",
        )
    }
    val onRefreshSubscriptionStatus: suspend () -> Unit = {}
    val onPurchase: suspend (SubscriptionPlan, Boolean) -> SubscriptionPurchaseOutcome = { _, _ ->
        error(
            "No purchase in previews",
        )
    }
    val onCheckPurchase: suspend () -> SubscriptionPurchaseOutcome = {
        error(
            "No payment in previews",
        )
    }
    val onRestorePurchases: suspend () -> SubscriptionRestoreStrategy = {
        error(
            "No restoration in previews",
        )
    }
    val onRecover: suspend (String) -> SubscriptionStatus? = {
        error(
            "No recovery in previews",
        )
    }
    val onSetAutoRenewal: suspend (Boolean) -> Unit = {
        error(
            "No renewal in previews",
        )
    }
    val observeExaminationChanges: () -> kotlinx.coroutines.flow.Flow<Unit> = {
        flowOf(
            Unit,
        )
    }
    val getSelectedTemplate: () -> UltrasoundExaminationTemplate? = { template }
    val onTemplateSelected: suspend (UltrasoundExaminationTemplate?) -> Unit = {}
    val onStartReportGeneration:
        suspend (
            UltrasoundExaminationRequest, UltrasoundExaminationReport?,
        ) -> UltrasoundExaminationReport =
        { _, _ ->
            error(
                "Report generation is forbidden in previews",
            )
        }
    val onRetryReportGeneration:
        suspend (UltrasoundExaminationReport) -> UltrasoundExaminationReport =
        {
            error(
                "Report generation is forbidden in previews",
            )
        }
    val onClinicalDataCleared: suspend (Boolean) -> Unit = {}
    val currentReport: (UltrasoundExaminationReport) -> UltrasoundExaminationReport = { it }
    val observeReports: ((UltrasoundExaminationReport) -> Unit) -> AutoCloseable = {
        AutoCloseable {}
    }

    val cameraPhotos: List<UltrasoundExaminationScanPhoto>
        get() =
            (1..6).map(
                ::makePhoto,
            )

    fun makeContainer(): DependencyContainer = container

    private fun makePhoto(
        captureNumber: Int,
    ): UltrasoundExaminationScanPhoto {
        val image =
            com.medical.doglyad.ai.camera.SimulatorCameraImageFactory
                .makeImage(
                    captureNumber,
                )
        try {
            val output = java.io.ByteArrayOutputStream()
            check(
                image.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    output,
                ),
            )
            return UltrasoundExaminationScanPhoto(
                "preview-photo-$captureNumber",
                Base64.encodeToString(
                    output.toByteArray(),
                    Base64.NO_WRAP,
                ),
            )
        } finally {
            image.recycle()
        }
    }
}
