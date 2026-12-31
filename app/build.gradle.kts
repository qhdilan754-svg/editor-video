plugins {
    alias(libs.plugins.android)
    alias(libs.plugins.kotlin)
    alias(libs.plugins.compose)
}
android {
    namespace = "com.dilan.editor"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.dilan.editor"
        minSdk = 26
        targetSdk = 36
        val run = System.getenv("GITHUB_RUN_NUMBER")?.toInt() ?: 1
        versionCode = run
        versionName = "0.1.$run"
    }
    signingConfigs {
        create("release") {
            System.getenv("KS_FILE")?.let {
                storeFile = file(it)
                storePassword = System.getenv("KS_PASS")
                keyAlias = System.getenv("KS_ALIAS")
                keyPassword = System.getenv("KS_KEY_PASS")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation(platform(libs.bom))
    implementation(libs.material3)
    implementation(libs.activity)
    implementation(libs.lifecycle)
    implementation(libs.core)
    implementation(libs.exoplayer)
    implementation(libs.ui)
    implementation(libs.transformer)
    implementation(libs.effect)
    implementation(libs.common)
}
