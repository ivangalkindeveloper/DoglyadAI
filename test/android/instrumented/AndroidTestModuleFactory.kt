package com.medical.doglyad.ai.tests

import android.content.Context
import com.medical.doglyad.ai.application.l10n.L10N
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.network.DHttpClient
import com.medical.doglyad.ai.repository.*
import com.medical.doglyad.ai.ui.DMessager
import io.ivangalkindeveloper.router.*
import kotlinx.serialization.json.*

class AndroidTestModuleFactory
constructor(
    context: Context,
    analytics: com.medical.doglyad.ai.application.analytics.AnalyticsManager =
        com.medical.doglyad.ai.application.analytics
            .AnalyticsManager(
                isEnabled = false,
            ),
    permissionManager: com.medical.doglyad.ai.application.manager.PermissionManagerInterface =
        PermissionManagerDouble(),
    makeUserSettingsRepository:
        (UserSettingsRepositoryInterface) -> UserSettingsRepositoryInterface =
        {
            it
        },
    makeReportRepository:
        (UltrasoundReportRepositoryInterface) -> UltrasoundReportRepositoryInterface =
        {
            it
        },
    makeDraftRepository:
        (UltrasoundDraftRepositoryInterface) -> UltrasoundDraftRepositoryInterface =
        {
            it
        },
    makeTemplateRepository: (TemplateRepositoryInterface) -> TemplateRepositoryInterface = {
        it
    },
    makeSubscriptionBackendRepository:
        (SubscriptionBackendRepositoryInterface) -> SubscriptionBackendRepositoryInterface =
        {
            it
        },
    makeSharedRepository: (SharedRepositoryInterface) -> SharedRepositoryInterface = {
        it
    },
    openCheckout: suspend (String) -> Boolean = {
        error(
            "No checkout in offline UI fixture",
        )
    },
    refreshSubscriptionStatus: suspend () -> SubscriptionStatus? = {
        error(
            "No subscription backend in offline UI fixture",
        )
    },
    startReportGeneration:
        suspend (
            UltrasoundExaminationRequest, UltrasoundExaminationReport?,
        ) -> UltrasoundExaminationReport =
        { _, _ ->
            error(
                "No generation in offline UI fixture",
            )
        },
    onClinicalDataCleared: (suspend (Boolean) -> Unit)? =
        null,
    userEmail: String? = null,
    currentReport: (UltrasoundExaminationReport) -> UltrasoundExaminationReport = {
        it
    },
    observeReports: ((UltrasoundExaminationReport) -> Unit) -> AutoCloseable = {
        AutoCloseable {}
    },
    retryReportGeneration: suspend (UltrasoundExaminationReport) -> UltrasoundExaminationReport = {
        error(
            "No generation in offline UI fixture",
        )
    },
    parseTranscript:
        suspend (
            String, String, String,
        ) -> com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundVoiceFormParseResponseDTO =
        { _, _, _ ->
            error(
                "No neural backend in offline UI fixture",
            )
        },
) {
    val database = MemoryDatabase()
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val fixture =
        json
            .parseToJsonElement(
                context.assets
                    .open(
                        "ru.json",
                    )
                    .bufferedReader()
                    .use { it.readText() },
            )
            .jsonObject
    private val config =
        json.decodeFromJsonElement<ApplicationConfig>(
            fixture.getValue(
                "application",
            ),
        )
    val l10n =
        L10N(
            json.decodeFromJsonElement(
                fixture.getValue(
                    "localization",
                ),
            ),
        )
    private val types =
        json.decodeFromJsonElement<
            List<UltrasoundExaminationTypeGroup>
        >(
            fixture.getValue(
                "examinationTypes",
            ),
        )
    private val models =
        json.decodeFromJsonElement<
            List<UltrasoundExaminationNeuralModel>
        >(
            fixture.getValue(
                "neuralModels",
            ),
        )
    private val securityDatabase =
        com.medical.doglyad.ai.database.DSecurityDatabase(
            MemoryKeyValueStore(),
        )
    val http =
        DHttpClient(
            baseUrl = "https://fixture.invalid",
            baseVersionPrefix = "/v1",
            interceptors =
                listOf(
                    com.medical.doglyad.ai.utility.appcheck
                        .AppCheckHttpInterceptor(
                            {
                            error(
                                "HTTP is forbidden in an offline UI fixture",
                            )
                        },
                            ),
                    com.medical.doglyad.ai.utility.subscription
                        .BillingHttpInterceptor(
                            "https://fixture.invalid",
                            "/v1",
                            securityDatabase,
                        ),
                    com.medical.doglyad.ai.network
                        .DLocaleInterceptor(
                            listOf(
                                "ru",
                            ),
                        ),
                ),
            json = json,
        )
    private val shared =
        makeSharedRepository(
            SharedRepository(
                database,
            ),
        )
    private val user =
        makeUserSettingsRepository(
            UserSettingsRepository(
                database,
                http,
                json,
            ),
        )
    private val settings =
        SettingsAI(
            TranscriberType.tOne,
            TranscriptParserType.server,
            models.first().id,
            false,
        )
    private val initialUser =
        UserSettings(
            userEmail,
            true,
            true,
            true,
            true,
            true,
        )
    private val billing =
        makeSubscriptionBackendRepository(
            SubscriptionBackendRepository(
                http,
                securityDatabase,
                shared::getAcceptedLegalDocumentDate,
                json,
            ),
        )
    val container =
        DependencyContainer(
            securityDatabase = securityDatabase,
            json = json,
            environment =
                com.medical.doglyad.ai.core.environment
                    .EnvironmentBase(
                        com.medical.doglyad.ai.core.environment.EnvironmentType
                            .development,
                        "https://fixture.invalid",
                    ),
            mockFactory =
                com.medical.doglyad.ai.utility.mock
                    .DefaultMockFactory(),
            version = "1.0.0",
            ultrasoundExaminationTypesById =
                types
                    .flatMap { it.examinationTypes }
                    .associateBy { it.id },
            ultrasoundExaminationTypeDefault =
                types.first().examinationTypes.first(),
            ultrasoundExaminationNeuralModelsById =
                models.associateBy { it.id },
            ultrasoundExaminationNeuralModelDefault =
                models.first(),
            sharedRepository = shared,
            ultrasoundReportRepository =
                makeReportRepository(
                    UltrasoundReportRepository(
                        database,
                        http,
                        json,
                    ),
                ),
            ultrasoundDraftRepository =
                makeDraftRepository(
                    UltrasoundDraftRepository(
                        database,
                    ),
                ),
            templateRepository =
                makeTemplateRepository(
                    TemplateRepository(
                        database,
                        http,
                        json,
                    ),
                ),
            settingsAIRepository =
                SettingsAIRepository(
                    database,
                    json,
                ),
            userSettingsRepository = user,
            subscriptionBackendRepository = billing,
            subscriptionRepositoryFactory =
                SubscriptionRepositoryFactory(
                    billing,
                    securityDatabase,
                    json,
                    openCheckout,
                ),
            examinationNeuralModelFactory =
                com.medical.doglyad.ai.neuralmodel
                    .DNeuralUltrasoundModelFactory(
                        proposalPrompt =
                            config.ultrasound.examinationNeuralModel
                                .proposalPrompt,
                        parameters =
                            com.medical.doglyad.ai.neuralmodel
                                .DNeuralGenerationParameters(
                                    config.ultrasound.examinationNeuralModel
                                        .temperature,
                                    config.ultrasound.examinationNeuralModel
                                        .maxTokens,
                                    config.ultrasound.examinationNeuralModel
                                        .maxContextTokens,
                                ),
                        parseTranscript = parseTranscript,
                    ),
            applicationConfig = config,
            language =
                Language(
                    config.locale,
                    listOf(
                        "ru",
                    ),
                ),
            l10n = l10n,
            ultrasoundExaminationTypeGroups = types,
            ultrasoundExaminationNeuralModels = models,
            initialSettingsAI = settings,
            initialUserSettings = initialUser,
            initialSubscriptionStatus = null,
            analytics = analytics,
            connectionManager =
                com.medical.doglyad.ai.application.manager
                    .ConnectionManager(
                        context,
                    ),
            permissionManager = permissionManager,
            initialRoute = ScreenType.scan,
        )
    val ultrasound =
        com.medical.doglyad.ai.application.viewmodel.ultrasound
            .UltrasoundRootViewModel(
                container,
            )
    val subscription =
        com.medical.doglyad.ai.application.viewmodel.subscription
            .SubscriptionRootViewModel(
                container,
                getStoredSettingsAI = {
                    ultrasound.storedSettingsAI
                },
            )
    val moduleStores = com.medical.doglyad.ai.application.viewmodel.DModuleStoreRegistry()
    val router: DRouter =
        Router(
            RouteScreen(
                ScreenType.scan,
            ),
        )
    val messager: DMessager = DMessager()
    val getSettingsAI: () -> SettingsAI = subscription::resolveSettingsAI
    val getNeuralModel: () -> UltrasoundExaminationNeuralModel = { ultrasound.neuralModel }
    val onNeuralModelSelected: suspend (UltrasoundExaminationNeuralModel) -> Unit =
        ultrasound::saveNeuralModel
    val onSettingsSaved:
        suspend (TranscriberType, TranscriptParserType, Boolean, Double?, Int?) -> Unit =
        ultrasound::saveSettingsAI
    val getUserSettings: () -> UserSettings = { ultrasound.storedUserSettings }
    val onUserSettingsSaved: suspend (String?, Boolean, Boolean, Boolean, Boolean) -> Unit =
        ultrasound::saveUserSettings
    val onNeedPatientConsentSaved: suspend (Boolean) -> Unit = ultrasound::saveIsNeedPatientConsent
    val onTemplateSaved: suspend (UltrasoundExaminationTemplate, () -> Unit) -> Unit =
        ultrasound::saveTemplate
    val onTemplateDeleted: suspend (String, () -> Unit) -> Unit = ultrasound::deleteTemplate
    val getSubscriptionStatus: () -> SubscriptionStatus? = { subscription.status }
    val observeSubscriptionStatus: () -> kotlinx.coroutines.flow.Flow<SubscriptionStatus?> = {
        subscription.observeStatus()
    }
    val onSubscriptionStatusUpdated: (SubscriptionStatus?) -> Unit = subscription::update
    val onRefreshSubscriptionStatus: suspend () -> Unit = { refreshSubscriptionStatus() }
    private val onPurchase: suspend (SubscriptionPlan, Boolean) -> SubscriptionPurchaseOutcome =
        subscription::purchase
    val onCheckPurchase: suspend () -> SubscriptionPurchaseOutcome = subscription::checkPurchase
    val onRestorePurchases: suspend () -> SubscriptionRestoreStrategy =
        subscription::restorePurchases
    val onRecover: suspend (String) -> SubscriptionStatus? = subscription::recover
    private val onSetAutoRenewal: suspend (Boolean) -> Unit = subscription::setAutoRenewal
    val observeExaminationChanges: () -> kotlinx.coroutines.flow.Flow<Unit> =
        ultrasound::observeChanges
    val getSelectedTemplate: () -> UltrasoundExaminationTemplate? = { ultrasound.template }
    val onTemplateSelected: suspend (UltrasoundExaminationTemplate?) -> Unit = {
        if (it == null) ultrasound.resetTemplate()
        else
            ultrasound.selectTemplate(
                it,
            )
    }
    val onStartReportGeneration:
        suspend (
            UltrasoundExaminationRequest, UltrasoundExaminationReport?,
        ) -> UltrasoundExaminationReport =
        startReportGeneration
    val onRetryReportGeneration:
        suspend (UltrasoundExaminationReport) -> UltrasoundExaminationReport =
        retryReportGeneration
    val onClinicalDataCleared: suspend (Boolean) -> Unit =
        onClinicalDataCleared ?: ultrasound::onClinicalDataCleared
    val currentReport: (UltrasoundExaminationReport) -> UltrasoundExaminationReport = currentReport
    val observeReports: ((UltrasoundExaminationReport) -> Unit) -> AutoCloseable = observeReports

    fun subscriptionStatus(
        type: SubscriptionType = SubscriptionType.pro,
        source: SubscriptionSource =
            SubscriptionSource.robokassa,
        planId: String = "pro_monthly",
        expiresAt: String? = null,
        isAutoRenewing: Boolean = true,
        availableCountPerDay: Int = 10,
    ): SubscriptionStatus =
        SubscriptionStatus(
            planId,
            type,
            config.entitlements.getValue(
                type,
            ),
            availableCountPerDay,
            source,
            expiresAt,
            isAutoRenewing,
        )

    fun savedUserSettings(): UserSettings? {
        val values = database.values
        if (
            values.keys.none {
                it in
                    listOf(
                        "userEmail",
                        "isRemarksVisible",
                        "isNeedPatientConsent",
                        "isRecommendationsIncluded",
                        "isPhotoRemarks",
                        "isDescriptionRemarks",
                    )
            }
        )
            return null
        return UserSettings(
            values["userEmail"],
            values["isNeedPatientConsent"]?.toBooleanStrict()
                ?: true,
            values["isRecommendationsIncluded"]?.toBooleanStrict()
                ?: true,
            values["isPhotoRemarks"]?.toBooleanStrict()
                ?: true,
            values["isDescriptionRemarks"]?.toBooleanStrict()
                ?: true,
            values["isRemarksVisible"]?.toBooleanStrict()
                ?: true,
        )
    }

    fun savedTemplates(): List<UltrasoundExaminationTemplate> =
        database.values
            .filterKeys {
                it.startsWith(
                    "template.",
                )
            }
            .values
            .map {
                json.decodeFromString<
                    com.medical.doglyad.ai.database.UltrasoundExaminationTemplateDB
                >(
                    it,
                )
            }
            .map { db ->
                UltrasoundExaminationTemplate.fromDB(
                    db,
                    types
                        .flatMap { it.examinationTypes }
                        .first {
                            it.id == db.ultrasoundExaminationTypeId
                        },
                )
            }
}
