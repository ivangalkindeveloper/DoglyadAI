pluginManagement {
    val androidPluginVersion = providers.gradleProperty("androidGradlePluginVersion").get()
    plugins {
        id("com.android.application") version androidPluginVersion
        id("com.android.library") version androidPluginVersion
    }
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://nexus-external.rustore.ru/repository/maven-rustore-exposed") {
            content { includeGroupByRegex("ru\\.rustore\\.sdk.*") }
        }
    }
}

val localProperties = java.util.Properties()
val localPropertiesFile = file("local.properties")

if (localPropertiesFile.isFile) {
    localPropertiesFile.inputStream().use { localProperties.load(it) }
}

if (
    providers.environmentVariable("ANDROID_HOME").orNull == null &&
        providers.environmentVariable("ANDROID_SDK_ROOT").orNull == null &&
        providers.systemProperty("android.home").orNull == null &&
        "android.home" !in gradle.startParameter.systemPropertiesArgs
) {
    localProperties.getProperty("sdk.dir")?.let { sdkDirectory ->
        gradle.startParameter.systemPropertiesArgs =
            gradle.startParameter.systemPropertiesArgs +
                ("android.home" to file(sdkDirectory).absolutePath)
    }
}

gradle.startParameter.initScripts =
    gradle.startParameter.initScripts + file("gradle/dependencies.init.gradle.kts")

rootProject.name = "DoglyadAI"

include(
    ":DoglyadAI",
    ":DoglyadAIUI",
    ":DoglyadAINetwork",
    ":DoglyadAIDatabase",
    ":DoglyadAICamera",
    ":DoglyadAISpeech",
    ":DoglyadAINeuralModel",
)

includeBuild("dependencies/dependencyinitializer/kotlin") { name = "DependencyInitializer" }

includeBuild("dependencies/handler/kotlin") { name = "Handler" }

includeBuild("dependencies/router/kotlin") { name = "Router" }

project(":DoglyadAI").projectDir = file("doglyadai")

project(":DoglyadAIUI").projectDir = file("doglyadaiui")

project(":DoglyadAINetwork").projectDir = file("doglyadainetwork")

project(":DoglyadAIDatabase").projectDir = file("doglyadaidatabase")

project(":DoglyadAICamera").projectDir = file("doglyadaicamera")

project(":DoglyadAISpeech").projectDir = file("doglyadaispeech")

project(":DoglyadAINeuralModel").projectDir = file("doglyadaineuralmodel")
