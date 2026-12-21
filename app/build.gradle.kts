import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

val signingProps = Properties()
val signingPropsFile = file("${System.getProperty("user.home")}/.gradle/lexkraft-signing.properties")
if (signingPropsFile.exists()) {
    signingPropsFile.inputStream().use { signingProps.load(it) }
}
val hasReleaseSigning = signingPropsFile.exists() && signingProps.getProperty("storeFile") != null

android {
    namespace = "com.kedharsairam.lexkraft"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.kedharsairam.lexkraft"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "0.2.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(checkNotNull(signingProps.getProperty("storeFile")))
                storePassword = signingProps.getProperty("storePassword")
                keyAlias = signingProps.getProperty("keyAlias")
                keyPassword = signingProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)
    // Core icon set only: the app uses ~9 glyphs, all in core. Extended
    // pulled hundreds of unused icons into the debug APK for no benefit.
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// Content integrity is a build gate, not advice: German units may use
// only vocabulary they taught. Wired into preBuild (assembles) and the
// unit-test task, mirroring the CI workflow's explicit checker step.
tasks.register<Exec>("checkGermanContent") {
    group = "verification"
    description = "Fail if a German unit uses a word it never taught."
    workingDir = rootDir
    commandLine("python3", "tools/check_unit_vocab.py", "content/german")
}
tasks.named("preBuild") { dependsOn("checkGermanContent") }
// Unit-test tasks are registered by AGP during variant realization, so
// match by name lazily instead of named() at configuration time.
tasks.matching { it.name.startsWith("test") && it.name.endsWith("UnitTest") }
    .configureEach { dependsOn("checkGermanContent") }
