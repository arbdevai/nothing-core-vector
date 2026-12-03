plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.nothing.proxy"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.nothing.proxy"
        minSdk = 33
        targetSdk = 34
        // Canonical versionCode: MAJOR * 10000 + MINOR * 100 + PATCH.
        versionCode = 10003
        versionName = "1.0.3"
    }

    signingConfigs {
        create("release") {
            // Release signing comes from the CI secrets (KEYSTORE_BASE64 is
            // decoded to $RUNNER_TEMP/signing/release.keystore by the
            // workflow). When the env vars are absent the block stays empty
            // and the release build falls back to the default (debug) config
            // instead of failing configuration -- CI always provides them.
            val keystorePath = System.getenv("RELEASE_KEYSTORE")
            if (!keystorePath.isNullOrEmpty()) {
                storeFile = file(keystorePath)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            val keystorePath = System.getenv("RELEASE_KEYSTORE")
            if (!keystorePath.isNullOrEmpty()) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = false
            isShrinkResources = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Xposed API 82 (classic). compileOnly: the Vector/LSPosed framework
    // provides these classes at runtime in every hooked process, so they
    // must NOT be packaged into the APK. The jar is vendored in app/libs
    // (it is not published on Maven Central); see app/libs/README.md for
    // provenance and verification.
    compileOnly(files("libs/XposedBridgeApi-82.jar"))
}
