plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
}

// Version: Die CI setzt sie bei jedem Release automatisch (z. B. 0.1.27, siehe
// .github/workflows/release.yml). Lokal gilt MAJOR.MINOR aus gradle.properties
// mit PATCH 0.
val appVersionName: String = providers.gradleProperty("teamathlon.version").orNull
    ?: "${providers.gradleProperty("teamathlon.versionBase").get()}.0"

// versionCode aus der Version ableiten: 1.2.3 -> 1020003. Jede neue Version
// ergibt eine größere Zahl, daran erkennen Android und Obtainium Updates.
val appVersionCode: Int = run {
    val teile = appVersionName.substringBefore('-').split('.')
    require(teile.size == 3 && teile.all { it.toIntOrNull() != null }) {
        "Version muss die Form MAJOR.MINOR.PATCH haben, z.B. 1.2.3 (war: $appVersionName)"
    }
    val (major, minor, patch) = teile.map { it.toInt() }
    require(minor < 100 && patch < 10000) { "MINOR muss kleiner als 100, PATCH kleiner als 10000 sein" }
    major * 1_000_000 + minor * 10_000 + patch
}

// Testversion für Sideload/Obtainium: eigene App-ID mit Endung .test, damit sie
// neben der späteren echten App läuft und nie als deren Update gilt.
val testBuild: Boolean = providers.gradleProperty("teamathlon.testBuild").orNull == "true"

// Signierung: Pfad und Passwörter kommen aus Umgebungsvariablen. Die CI nutzt
// dafür den öffentlichen Testschlüssel aus ci/. Der echte Release-Schlüssel
// liegt nie im Repo.
val releaseKeystore: String? = providers.environmentVariable("TEAMATHLON_KEYSTORE").orNull

android {
    namespace = "io.github.greenwonka85.teamathlon.android"
    compileSdk = 36

    defaultConfig {
        // Die App-ID ist nach der ersten Veröffentlichung nicht mehr änderbar.
        applicationId = "io.github.greenwonka85.teamathlon"
        // Health Connect setzt Android 9 (API 28) voraus.
        minSdk = 28
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersionName
    }

    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = file(releaseKeystore)
                storePassword = providers.environmentVariable("TEAMATHLON_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("TEAMATHLON_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("TEAMATHLON_KEY_PASSWORD").get()
            }
        }
    }

    buildTypes {
        release {
            // Ohne Schlüssel entsteht ein unsigniertes APK (nur zur Build-Prüfung).
            signingConfig = signingConfigs.findByName("release")
            if (testBuild) {
                applicationIdSuffix = ".test"
                versionNameSuffix = "-test"
            }
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    // F-Droid: keine von Google signierten Abhängigkeits-Metadaten im APK.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

// Nur freie Bibliotheken: keine Google Play Services, kein Firebase, kein ML Kit.
dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
