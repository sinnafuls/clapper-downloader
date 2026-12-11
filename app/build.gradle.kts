import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Release signing comes from keystore.properties (git-ignored). Without it, release
// builds fall back to the debug key so the project still builds from a fresh clone.
val keystoreProps = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use(::load)
}

android {
    namespace = "com.azazel.clapperdl"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.azazel.clapperdl"
        minSdk = 26
        // 34 keeps the settings screen out of Android 15's forced edge-to-edge.
        targetSdk = 34
        versionCode = 4
        versionName = "1.3"
    }

    signingConfigs {
        if (keystoreProps.containsKey("storeFile")) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // Hooks are found by name through reflection; shrinking would break them.
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        // An Xposed module is never published to Play, so Play's target SDK floor does not apply.
        disable += "ExpiredTargetSdkVersion"
    }

    packaging {
        resources.excludes += setOf("META-INF/*.version", "kotlin/**", "DebugProbesKt.bin")
    }
}

base.archivesName.set("clapper-downloader-${android.defaultConfig.versionName}")

dependencies {
    compileOnly(libs.xposed.api)
}
