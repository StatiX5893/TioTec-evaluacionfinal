plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val consejosUrl = providers.gradleProperty("tiotecConsejosUrl").orElse("")

android {
    namespace = "com.example.tiotecpreventivo"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.tiotecpreventivo"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "EVALUACIONES_URL", "\"\"")
        buildConfigField("String", "PLAN_URL", "\"\"")
        val endpoint = consejosUrl.get().trim().replace("\\", "\\\\").replace("\"", "\\\"")
        buildConfigField("String", "CONSEJOS_URL", "\"$endpoint\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
            buildConfigField("String", "EVALUACIONES_URL", "\"http://10.0.2.2:8081/\"")
            buildConfigField("String", "PLAN_URL", "\"http://10.0.2.2:8082/\"")
        }
        release {
            applicationIdSuffix = ".entrega"
            buildConfigField("String", "EVALUACIONES_URL", "\"http://10.0.2.2:8081/\"")
            buildConfigField("String", "PLAN_URL", "\"http://10.0.2.2:8082/\"")
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation("androidx.navigation:navigation-compose:2.9.8")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.12.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
