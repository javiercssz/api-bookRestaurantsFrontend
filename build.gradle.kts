// build.gradle.kts (Project Level) - CÓDIGO FINAL CORREGIDO PARA KTS

plugins {
    // 1. Plugin de Kotlin (Versión estable 1.8.20)
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false

    // 2. Plugin de Android Gradle (AGP)
    id("com.android.application") version "8.2.2" apply false

    // 3. Plugin de Google Services (Firebase)
    id("com.google.gms.google-services") version "4.4.0" apply false
}