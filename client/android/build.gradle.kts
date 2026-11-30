plugins {
    id("com.android.application") apply false
    id("com.android.library") apply false
    kotlin("android") version "2.3.21" apply false
    kotlin("jvm") version "2.3.21" apply false
    kotlin("plugin.serialization") version "2.3.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21" apply false
    id("com.google.devtools.ksp") version "2.3.6" apply false
    id("com.google.firebase.crashlytics") version "3.0.8" apply false
}
