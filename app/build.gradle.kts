plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.gms.google.services)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.example.reservarestauranteapp"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.reservarestauranteapp"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        dataBinding = true
        viewBinding = true
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1" // <--- ¡ESTO TAMBIÉN!
    }
}

dependencies {

    /*implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.firebase.auth)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    // Import the BoM for the Firebase platform
    //noinspection UseTomlInstead
    implementation(platform("com.google.firebase:firebase-bom:34.6.0"))

    // Add the dependency for the Firebase Authentication library
    // When using the BoM, you don't specify versions in Firebase library dependencies
    implementation(libs.firebase.auth)

    // ... otras dependencias existentes ...
    implementation(platform("com.google.firebase:firebase-bom:34.6.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")

    // Añade esta línea simple y estable:
    implementation("com.google.android.gms:play-services-auth:21.4.0")
    // Retrofit (Librería de Red)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")

    // GSON (Conversor JSON a Kotlin Data Classes)
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // Coroutines (Para manejar peticiones asíncronas)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("com.google.android.gms:play-services-maps:18.2.0")

    // 1. Dependencia principal de Fragmentos KTX (Necesaria para manejar Fragmentos en Kotlin)
    implementation("androidx.fragment:fragment-ktx:1.6.2")
// Versión 1.6.2 o superior
// 2. Dependencia para usar by viewModels() dentro de Fragmentos (Lifecycle KTX)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
// Versión 2.7.0 es la más reciente estable

    //implementation("com.google.firebase:firebase-messaging")
    implementation("com.google.firebase:firebase-inappmessaging:22.0.2")
    implementation("com.google.firebase:firebase-inappmessaging-display:22.0.2")*/
    // build.gradle (Module: app) - CÓDIGO OPTIMIZADO

        // ===== ANDROIDX & MATERIAL (Dependencias base) =====
        implementation(libs.androidx.core.ktx)
        implementation(libs.androidx.appcompat)
        implementation(libs.material)
        implementation(libs.androidx.activity)
        implementation(libs.androidx.constraintlayout)

        // Lifecycle, ViewModels y Fragments (Necesario para by viewModels())
        implementation("androidx.fragment:fragment-ktx:1.6.2")
        implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")

        // Maps
        implementation("com.google.android.gms:play-services-maps:18.2.0")

        // ===== RETROFIT & COROUTINES (Red) =====
        implementation("com.squareup.retrofit2:retrofit:2.9.0")
        implementation("com.squareup.retrofit2:converter-gson:2.9.0")
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

        // ===== FIREBASE (BoM) - Declaración ÚNICA =====
        // Importación del BoM (Bill of Materials) - Debe ser la PRIMERA instancia de Firebase
        implementation(platform("com.google.firebase:firebase-bom:34.6.0"))

        // ===== FIREBASE (Implementaciones) - SIN NÚMERO DE VERSIÓN =====
        // Dependencias cubiertas por el BoM:
        implementation(libs.firebase.auth) // (Usa alias, si está en libs.versions.toml)
        implementation("com.google.firebase:firebase-firestore")
        implementation("com.google.firebase:firebase-inappmessaging") // Dejar que el BoM maneje la versión
        implementation("com.google.firebase:firebase-inappmessaging-display") // Dejar que el BoM maneje la versión
        implementation("com.google.android.gms:play-services-auth:21.4.0") // GMS aún requiere versión
        implementation("com.google.firebase:firebase-messaging")

    // AÑADE ESTAS LÍNEAS:
    val composeBom = platform("androidx.compose:compose-bom:2024.04.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    // Para los iconos (como el reloj y el calendario)
    implementation("androidx.compose.material:material-icons-extended")
        // ===== TESTING =====
        testImplementation(libs.junit)
        androidTestImplementation(libs.androidx.junit)
        androidTestImplementation(libs.androidx.espresso.core)

    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

}
