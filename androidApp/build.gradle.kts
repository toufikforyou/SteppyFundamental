plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

val keyFile = providers.environmentVariable("STEPPY_KEYSTORE_FILE").orNull

android {
    namespace = "dev.toufikforyou.steppyfundamental"
    compileSdk = libs.versions.compile.sdk.get().toInt()

    defaultConfig {
        applicationId = "dev.toufikforyou.steppyfundamental"
        minSdk = libs.versions.min.sdk.get().toInt()
        targetSdk = libs.versions.target.sdk.get().toInt()
        versionCode = providers.gradleProperty("steppy.build").get().toInt()
        versionName = providers.gradleProperty("steppy.version").get()
    }

    buildFeatures {
        compose = true
    }

    signingConfigs {
        if (keyFile != null) {
            create("steppy") {
                storeFile = file(keyFile)
                storePassword = providers.environmentVariable("STEPPY_KEYSTORE_PASSWORD").get()
                keyAlias = "steppy"
                keyPassword = storePassword
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName(if (keyFile != null) "steppy" else "debug")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
}
