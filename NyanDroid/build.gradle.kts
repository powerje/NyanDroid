plugins {
    id("com.android.application")
}

// Added GitHub Actions CI workflow for automated builds and testing

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

val nyanKeystore = providers.gradleProperty("NYAN_KEYSTORE").orNull

android {
    compileSdk = 36
    defaultConfig {
        targetSdk = 36
        minSdk = 30
        versionCode = 21
        applicationId = "com.powerje.nyan"
        versionName = "2.2.0"
    }

    signingConfigs {
        if (nyanKeystore != null) {
            create("release") {
                storeFile = file(nyanKeystore)
                storePassword = providers.gradleProperty("NYAN_STORE_PASSWORD").get()
                keyAlias = providers.gradleProperty("NYAN_KEY_ALIAS").get()
                keyPassword = providers.gradleProperty("NYAN_KEY_PASSWORD").get()
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        getByName("release") {
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    namespace = "com.powerje.nyan"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildToolsVersion = "36.0.0"
}

dependencies {
    implementation( "org.jetbrains.kotlin:kotlin-stdlib-jdk8:2.3.20")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.preference:preference:1.2.1")
}
