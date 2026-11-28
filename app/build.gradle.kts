import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.sentry.android.gradle)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}
val sentryDsn = (project.findProperty("SENTRY_DSN") as? String)
    ?: localProperties.getProperty("SENTRY_DSN")
    ?: (System.getenv("SENTRY_DSN") ?: "")

val releaseStorePassword = (project.findProperty("KEYSTORE_PASSWORD") as? String)
    ?: localProperties.getProperty("KEYSTORE_PASSWORD")
    ?: System.getenv("KEYSTORE_PASSWORD")

val releaseKeyPassword = (project.findProperty("KEY_PASSWORD") as? String)
    ?: localProperties.getProperty("KEY_PASSWORD")
    ?: System.getenv("KEY_PASSWORD")

val sentryPropertiesFile = rootProject.file("sentry.properties")
val sentryProperties = Properties().apply {
    if (sentryPropertiesFile.exists()) {
        sentryPropertiesFile.inputStream().use { load(it) }
    }
}
val sentryAuthToken = System.getenv("SENTRY_AUTH_TOKEN")
    ?: sentryProperties.getProperty("auth.token")

sentry {
    url.set("https://de.sentry.io/")
    org.set("sprachcafe-polnisch-ev")
    projectName.set("sprachcafe-member")
    authToken.set(sentryAuthToken)
    includeProguardMapping.set(true)
    autoUploadProguardMapping.set(!sentryAuthToken.isNullOrBlank())
    includeSourceContext.set(!sentryAuthToken.isNullOrBlank())
    autoInstallation {
        enabled.set(true)
    }
}

android {
    namespace = "org.sprachcafe.member"
    compileSdk = 36

    defaultConfig {
        applicationId = "org.sprachcafe.member"
        minSdk = 26
        targetSdk = 36
        versionCode = System.getenv("BUILD_NUMBER")?.toIntOrNull() ?: 2
        versionName = "1.0.${System.getenv("BUILD_NUMBER") ?: "2"}"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        buildConfigField("String", "SENTRY_DSN", "\"$sentryDsn\"")
    }

    signingConfigs {
        create("release") {
            storeFile = file("../keystore/release.keystore")
            storePassword = releaseStorePassword
            keyAlias = "sprachcafe-key"
            keyPassword = releaseKeyPassword
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            val releaseKeystoreExists = file("../keystore/release.keystore").exists()
            val hasKeystorePasswords = !releaseStorePassword.isNullOrBlank() && !releaseKeyPassword.isNullOrBlank()
            signingConfig = if (releaseKeystoreExists && hasKeystorePasswords) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }
        }
        debug {
            applicationIdSuffix = ".debug"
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

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.zxing.core)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.play.app.update)
    implementation(libs.play.app.update.ktx)

    debugImplementation(libs.androidx.compose.ui.tooling)
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
