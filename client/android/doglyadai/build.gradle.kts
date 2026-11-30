import com.android.build.api.variant.ResValue
import groovy.json.JsonSlurper
import java.net.URI
import java.util.Properties

plugins {
    id("com.android.application")
    kotlin("android")
    kotlin("plugin.serialization")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.firebase.crashlytics")
}

val environmentConfigs =
    listOf("local", "development", "production").associateWith { flavor ->
        Properties().apply {
            providers
                .fileContents(rootProject.layout.projectDirectory.file("config/$flavor.properties"))
                .asText
                .orNull
                ?.reader()
                ?.use { load(it) }
        }
    }

fun config(flavor: String, name: String, fallback: String = "") =
    providers.gradleProperty("$flavor.$name").orNull
        ?: environmentConfigs.getValue(flavor).getProperty(name, fallback)

fun quoted(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

fun firebaseConfig(flavor: String, applicationId: String): Map<String, String> {
    val path = "firebase/$flavor/google-services.json"
    val contents =
        providers.fileContents(rootProject.layout.projectDirectory.file(path)).asText.orNull
            ?: return emptyMap()
    val document =
        try {
            JsonSlurper().parseText(contents) as? Map<*, *>
        } catch (_: Exception) {
            throw GradleException("Invalid JSON in $path")
        } ?: throw GradleException("Expected a JSON object in $path")
    val client =
        (document["client"] as? List<*>)?.filterIsInstance<Map<*, *>>()?.singleOrNull {
            val info = it["client_info"] as? Map<*, *>
            val androidInfo = info?.get("android_client_info") as? Map<*, *>
            androidInfo?.get("package_name") == applicationId
        } ?: throw GradleException("$path must contain one Android client for $applicationId")
    val clientInfo = client["client_info"] as? Map<*, *>
    val projectInfo = document["project_info"] as? Map<*, *>
    val apiKey =
        (client["api_key"] as? List<*>)
            ?.filterIsInstance<Map<*, *>>()
            ?.mapNotNull { it["current_key"] as? String }
            ?.firstOrNull { it.isNotBlank() }
    return mapOf(
            "firebaseApplicationId" to (clientInfo?.get("mobilesdk_app_id") as? String),
            "firebaseApiKey" to apiKey,
            "firebaseProjectId" to (projectInfo?.get("project_id") as? String),
        )
        .mapValues { (key, value) ->
            value?.takeIf { it.isNotBlank() }
                ?: throw GradleException("$path is missing $key for $applicationId")
        }
}

android {
    namespace = "com.medical.doglyad.ai"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.medical.doglyad.ai"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    flavorDimensions += "environment"
    productFlavors {
        create("local") {
            dimension = "environment"
            applicationIdSuffix = ".local"
            manifestPlaceholders["isCleartextPermitted"] = "true"
        }
        create("development") {
            dimension = "environment"
            applicationIdSuffix = ".development"
            manifestPlaceholders["isCleartextPermitted"] = "false"
        }
        create("production") {
            dimension = "environment"
            manifestPlaceholders["isCleartextPermitted"] = "false"
        }
    }
    productFlavors.all {
        val expectedEnvironment = if (name == "production") "production" else "development"
        val environment = config(name, "ENVIRONMENT", expectedEnvironment)
        require(environment == expectedEnvironment) {
            "config/$name.properties: ENVIRONMENT must be $expectedEnvironment"
        }
        val baseUrl = config(name, "BASE_URL", if (name == "local") "http://10.0.2.2:8000" else "")
        if (baseUrl.isNotBlank()) {
            val uri = runCatching { URI(baseUrl) }.getOrNull()
            require(
                uri?.host != null &&
                    uri.rawUserInfo == null &&
                    (uri.scheme == "https" || name == "local" && uri.scheme == "http")
            ) {
                "config/$name.properties: BASE_URL must be an absolute ${if (name == "local") "HTTP(S)" else "HTTPS"} URL without Xcode escaping"
            }
        }
        buildConfigField("String", "ENVIRONMENT", quoted(environment))
        buildConfigField("String", "BASE_URL", quoted(baseUrl))
        val firebase =
            firebaseConfig(name, defaultConfig.applicationId!! + (applicationIdSuffix ?: ""))
        listOf("firebaseApplicationId", "firebaseApiKey", "firebaseProjectId").forEach { key ->
            val constant = key.replace(Regex("([a-z])([A-Z])"), "$1_$2").uppercase()
            val value = firebase[key] ?: config(name, constant)
            buildConfigField("String", constant, quoted(value))
            when (key) {
                "firebaseApplicationId" -> resValue("string", "google_app_id", value)
                "firebaseApiKey" -> resValue("string", "google_api_key", value)
                "firebaseProjectId" -> resValue("string", "project_id", value)
            }
        }
    }
    buildTypes {
        debug {}
        release { isMinifyEnabled = false }
    }
    packaging { jniLibs.useLegacyPackaging = true }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    sourceSets.getByName("debug").assets.srcDir("../../../test/fixtures/development")
    sourceSets.getByName("debug").assets.srcDir("../../../docs/legal")
    sourceSets.getByName("test").java.srcDir("../../../test/android/unit")
    sourceSets.getByName("test").java.srcDir("../../../test/android/support")
    sourceSets.getByName("androidTest").java.srcDir("../../../test/android/instrumented")
    sourceSets.getByName("androidTest").java.srcDir("../../../test/android/support")
    sourceSets.getByName("androidTest").assets.srcDir("../../../test/fixtures/development")
    sourceSets.getByName("androidTest").assets.srcDir("../../../backend/main/mock/ru")
    sourceSets.getByName("androidTest").assets.srcDir("../../../test/android/fixtures/gallery")
    sourceSets.getByName("test").resources.srcDir("../../../test/android/fixtures")
}

androidComponents {
    onVariants(selector().withBuildType("debug").withFlavor("environment" to "local")) { variant ->
        val token = config("local", "APP_CHECK_DEBUG_TOKEN").trim()
        if (token.isNotEmpty() && !token.contains("$(") && !token.contains("\${")) {
            variant.resValues.put(
                variant.makeResValueKey("string", "firebase_app_check_debug_token"),
                ResValue(token, "Local debug App Check token; never generated for release"),
            )
        }
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.3")
    listOf(
            "DoglyadAIUI",
            "DoglyadAINetwork",
            "DoglyadAIDatabase",
            "DoglyadAICamera",
            "DoglyadAISpeech",
            "DoglyadAINeuralModel",
        )
        .forEach { implementation(project(":$it")) }
    implementation("io.ivangalkindeveloper:dependency-initializer:4.0.0")
    implementation("io.ivangalkindeveloper:handler:2.0.0")
    implementation("io.ivangalkindeveloper:router-compose:2.0.0")
    implementation(platform("androidx.compose:compose-bom:2025.09.01"))
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")
    implementation("com.google.android.play:review:2.0.2")
    implementation("ru.rustore.sdk:review:10.5.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    implementation(platform("com.google.firebase:firebase-bom:34.5.0"))

    implementation("com.google.firebase:firebase-appcheck-playintegrity:20.1.0")
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-crashlytics")
    debugImplementation("com.google.firebase:firebase-appcheck-debug:20.1.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    androidTestImplementation(platform("androidx.compose:compose-bom:2025.09.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
