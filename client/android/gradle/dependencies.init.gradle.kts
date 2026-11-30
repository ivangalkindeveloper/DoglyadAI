val androidRoot = initscript.sourceFile!!.parentFile.parentFile
val versions =
    java.util.Properties().apply {
        androidRoot.resolve("gradle.properties").inputStream().use { load(it) }
    }
val androidPluginVersion = versions.getProperty("androidGradlePluginVersion")
val dependenciesRoot = androidRoot.resolve("dependencies").toPath()

gradle.beforeSettings {
    if (settingsDir.toPath().startsWith(dependenciesRoot)) {
        pluginManagement.resolutionStrategy.eachPlugin {
            if (requested.id.id in listOf("com.android.application", "com.android.library")) {
                useVersion(androidPluginVersion)
            }
        }
    }
}
