package com.medical.doglyad.ai.core.initialization

import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.medical.doglyad.ai.BuildConfig
import com.medical.doglyad.ai.application.analytics.AnalyticsManager
import com.medical.doglyad.ai.application.manager.ConnectionManager
import com.medical.doglyad.ai.core.environment.*
import com.medical.doglyad.ai.database.*
import com.medical.doglyad.ai.network.*
import com.medical.doglyad.ai.repository.*
import com.medical.doglyad.ai.utility.appcheck.AppCheckHttpInterceptor
import com.medical.doglyad.ai.utility.subscription.BillingHttpInterceptor
import io.ivangalkindeveloper.dependencyinitializer.*
import kotlinx.coroutines.tasks.await

internal val InitializationProcess.Companion.stepsTier1: StepSet<InitializationProcess>
    get() =
        StepSet(
            sync =
                listOf(
                    SyncInitializationStep(
                        title = "Environment",
                    ) { process: InitializationProcess ->
                        require(
                            BuildConfig.BASE_URL.isNotBlank(),
                        )
                        require(
                            BuildConfig.FLAVOR == "local" ||
                                BuildConfig.BASE_URL
                                    .startsWith(
                                        "https://",
                                    ),
                        )
                        process.environment =
                            EnvironmentBase(
                                EnvironmentType.valueOf(
                                    BuildConfig.ENVIRONMENT,
                                ),
                                BuildConfig.BASE_URL,
                            )
                    },
                    SyncInitializationStep(
                        title = "Application version label",
                    ) { process: InitializationProcess ->
                        process.version = BuildConfig.VERSION_NAME
                    },
                    SyncInitializationStep(
                        title = "Manager",
                    ) { process: InitializationProcess ->
                        process.analytics = AnalyticsManager()
                        process.connectionManager =
                            ConnectionManager(
                                    process.context,
                                )
                                .also { it.start() }
                        process.permissionManager =
                            com.medical.doglyad.ai.application.manager
                                .PermissionManager(
                                    process.context,
                                    process.requestPermission,
                                )
                        process.mockFactory =
                            com.medical.doglyad.ai.utility.mock.DefaultMockFactory()
                    },
                    SyncInitializationStep(
                        title = "Database",
                    ) { process: InitializationProcess ->
                        process.database =
                            DDatabase(
                                process.context,
                            )
                        process.securityDatabase =
                            DSecurityDatabase(
                                process.context,
                            )
                    },
                    SyncInitializationStep(
                        title = "Network",
                    ) { process: InitializationProcess ->
                        process.httpClient =
                            DHttpClient(
                                baseUrl =
                                    process.environment
                                        .baseUrl,
                                baseVersionPrefix =
                                    process.environment
                                        .baseVersionPrefix,
                                interceptors =
                                    listOf(
                                        DLocaleInterceptor(
                                            process
                                                .preferredLanguageIdentifiers,
                                        ),
                                        DAppVersionInterceptor(
                                            BuildConfig
                                                .VERSION_NAME,
                                        ),
                                        AppCheckHttpInterceptor(
                                            {
                                            FirebaseAppCheck.getInstance()
                                                .getAppCheckToken(
                                                    false,
                                                )
                                                .await()
                                                .token
                                        },
                                            ),
                                        BillingHttpInterceptor(
                                            process.environment
                                                .baseUrl,
                                            process.environment
                                                .baseVersionPrefix,
                                            process
                                                .securityDatabase,
                                        ),
                                    ),
                                json = process.json,
                            )
                    },
                    SyncInitializationStep(
                        title = "Repository",
                    ) { process: InitializationProcess ->
                        process.sharedRepository =
                            SharedRepository(
                                process.database,
                            )
                        process.settingsAIRepository =
                            SettingsAIRepository(
                                process.database,
                                process.json,
                            )
                        process.ultrasoundReportRepository =
                            UltrasoundReportRepository(
                                process.database,
                                process.httpClient,
                                process.json,
                            )
                        process.ultrasoundDraftRepository =
                            UltrasoundDraftRepository(
                                process.database,
                            )
                        process.templateRepository =
                            TemplateRepository(
                                process.database,
                                process.httpClient,
                                process.json,
                            )
                        process.userSettingsRepository =
                            UserSettingsRepository(
                                process.database,
                                process.httpClient,
                                process.json,
                            )
                    },
                    SyncInitializationStep(
                        title = "Firebase",
                    ) { process: InitializationProcess ->
                        if (
                            FirebaseApp.getApps(
                                    process.context,
                                )
                                .isEmpty()
                        ) {
                            require(
                                BuildConfig.FIREBASE_APPLICATION_ID.isNotBlank() &&
                                    BuildConfig.FIREBASE_PROJECT_ID.isNotBlank() &&
                                    BuildConfig.FIREBASE_API_KEY
                                        .isNotBlank(),
                            )
                            FirebaseApp.initializeApp(
                                process.context,
                                FirebaseOptions.Builder()
                                    .setApplicationId(
                                        BuildConfig
                                            .FIREBASE_APPLICATION_ID,
                                    )
                                    .setApiKey(
                                        BuildConfig
                                            .FIREBASE_API_KEY,
                                    )
                                    .setProjectId(
                                        BuildConfig
                                            .FIREBASE_PROJECT_ID,
                                    )
                                    .build(),
                            )
                        }

                        val provider =
                            if (BuildConfig.DEBUG) {
                                Class.forName(
                                        "com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory",
                                    )
                                    .getMethod(
                                        "getInstance",
                                    )
                                    .invoke(
                                        null,
                                    ) as com.google.firebase.appcheck.AppCheckProviderFactory
                            } else PlayIntegrityAppCheckProviderFactory.getInstance()
                        FirebaseAppCheck.getInstance()
                            .installAppCheckProviderFactory(
                                provider,
                            )
                        FirebaseAnalytics.getInstance(
                                process.context,
                            )
                            .setAnalyticsCollectionEnabled(
                                true,
                            )
                        FirebaseCrashlytics.getInstance()
                            .setCrashlyticsCollectionEnabled(
                                true,
                            )
                        checkNotNull(
                                process.analytics,
                            )
                            .applicationOpened(
                                process.environment.type,
                                process.version,
                            )
                    },
                    SyncInitializationStep(
                        title = "Subscriptions",
                    ) { process: InitializationProcess ->
                        process.subscriptionBackendRepository =
                            SubscriptionBackendRepository(
                                process.httpClient,
                                process.securityDatabase,
                                process.sharedRepository::
                                    getAcceptedLegalDocumentDate,
                                process.json,
                            )
                        process.subscriptionRepositoryFactory =
                            SubscriptionRepositoryFactory(
                                process
                                    .subscriptionBackendRepository,
                                process.securityDatabase,
                                process.json,
                                process.openCheckout,
                            )
                    },
                    SyncInitializationStep(
                        title = "Internet connection",
                    ) { process: InitializationProcess ->
                        if (process.connectionManager?.isConnected != true)
                            throw InitializationError.noInternetConnection
                    },
                ),
        )
