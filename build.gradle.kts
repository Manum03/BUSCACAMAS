// Archivo de compilación principal: solo declara los plugins que usa el módulo :app.
plugins {
    id("com.android.application") version "8.13.2" apply false
    id("org.jetbrains.kotlin.android") version "2.1.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.0" apply false
    // Firebase: procesa app/google-services.json
    id("com.google.gms.google-services") version "4.4.2" apply false
}
