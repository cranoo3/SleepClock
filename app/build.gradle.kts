plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "dev.cranoo.sleepclock"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.cranoo.sleepclock"
        minSdk = 30 // Android 11
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // 通常ビルド（デバッグ）: 2時間で自動スリープ
            buildConfigField("long", "CLOCK_VISIBLE_DURATION_MS", "7200000L")
        }
        create("fordebug") {
            initWith(getByName("debug"))
            // テスト用ビルド: 2秒で自動スリープ
            buildConfigField("long", "CLOCK_VISIBLE_DURATION_MS", "2000L")
            matchingFallbacks += listOf("debug")
        }
        release {
            isMinifyEnabled = false
            // 本番ビルド: 2時間で自動スリープ
            buildConfigField("long", "CLOCK_VISIBLE_DURATION_MS", "7200000L")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        // Android 11 (API 30) 未満をサポートする場合に備えて coreLibraryDesugaring を検討することも可能ですが、
        // 今回は API 30 なので java.time はそのままでも概ね動作します。
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}