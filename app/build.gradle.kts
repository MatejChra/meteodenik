plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)   // generuje kód pro @Serializable
    alias(libs.plugins.ksp)                    // generátor kódu pro Room i Hilt
    alias(libs.plugins.room)                   // export schématu databáze
    alias(libs.plugins.hilt)                   // vkládání závislostí
}

android {
    namespace = "cz.utb.meteodenik"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "cz.utb.meteodenik"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true      // bez toho neexistuje BuildConfig.DEBUG
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

room { schemaDirectory("$projectDir/schemas") }     // JSON se schématem – patří do Gitu
ksp { arg("room.generateKotlin", "true") }          // Room generuje Kotlin

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)              // NavHost, NavController
    implementation(libs.androidx.lifecycle.viewmodel.compose)     // funkce viewModel()
    implementation(libs.androidx.lifecycle.runtime.compose)       // collectAsStateWithLifecycle()
    implementation(libs.retrofit)                                 // HTTP klient z rozhraní s anotacemi
    implementation(libs.retrofit.kotlinx.serialization)           // konvertor JSON pro Retrofit
    implementation(libs.kotlinx.serialization.json)               // samotný převod JSON
    implementation(platform(libs.okhttp.bom))                     // BOM -> platform(), ne obyčejná závislost
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)               // výpis provozu do Logcatu (jen debug)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)                              // ksp(), NE implementation()
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose) // hiltViewModel() v Compose
    implementation(libs.androidx.work.runtime.ktx)                 // WorkManager + CoroutineWorker
    implementation(libs.androidx.hilt.work)                        // @HiltWorker, HiltWorkerFactory
    ksp(libs.androidx.hilt.compiler)                               // generátor pro @HiltWorker (androidx.hilt)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)                // runTest, setMain
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.work.testing)          // WorkManagerTestInitHelper
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}