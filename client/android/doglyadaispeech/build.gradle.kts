plugins {
    id("com.android.library")
    kotlin("plugin.serialization")
    kotlin("android")
}

val whisperKitRuntime by configurations.creating
val prepareWhisperKit by
    tasks.registering(Exec::class) {
        inputs.dir(file("../dependencies/whisperkit/cpp"))
        inputs.dir(file("../dependencies/whisperkit/jni"))
        inputs.dir(file("../dependencies/whisperkit/android/whisperkit/src/main/java"))
        inputs.dir("native")
        inputs.files(whisperKitRuntime)
        outputs.dir(layout.buildDirectory.dir("whisperkit"))
        doFirst {
            commandLine(
                "python3",
                file("native/prepare.py"),
                "--upstream",
                file("../dependencies/whisperkit"),
                "--output",
                layout.buildDirectory.dir("whisperkit").get().asFile,
                "--runtime",
                whisperKitRuntime.singleFile,
            )
        }
    }

tasks.configureEach {
    if (
        name == "preBuild" ||
            name.startsWith("configureCMake") ||
            name.startsWith("buildCMake") ||
            name.startsWith("compile") && name.endsWith("Kotlin")
    )
        dependsOn(prepareWhisperKit)
}

android {
    namespace = "com.medical.doglyad.ai.speech"
    compileSdk = 36
    ndkVersion = "29.0.13113456"
    defaultConfig {
        minSdk = 26
        ndk { abiFilters += "arm64-v8a" }
        externalNativeBuild { cmake { arguments += "-DANDROID_STL=c++_shared" } }
    }
    externalNativeBuild {
        cmake {
            path = file("native/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    sourceSets
        .getByName("main")
        .java
        .srcDir(layout.buildDirectory.dir("whisperkit/source/android/whisperkit/src/main/java"))
    sourceSets.getByName("main").jniLibs.srcDir(layout.buildDirectory.dir("whisperkit/jni"))
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    whisperKitRuntime("com.argmaxinc:whisperkit:0.3.3@aar")
    implementation("io.ktor:ktor-client-core:3.1.0")
    implementation("io.ktor:ktor-client-cio:3.1.0")
    implementation("io.ktor:ktor-client-content-negotiation:3.1.0")
    implementation("io.ktor:ktor-serialization-kotlinx-json:3.1.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
}
