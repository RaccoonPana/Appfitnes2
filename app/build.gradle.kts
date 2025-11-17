import java.util.Properties
import java.io.FileInputStream

// --- PLUGINS --- 
// Los plugins son como "herramientas extra" que le dan superpoderes a Gradle.
plugins {
    // Plugin básico para construir una aplicación de Android.
    alias(libs.plugins.android.application)
    // Plugin para que el proyecto entienda y compile código Kotlin.
    alias(libs.plugins.kotlin.android)
    // Plugin para el procesamiento de anotaciones de Kotlin (esencial para Room).
    id("kotlin-kapt")
    // Plugin que nos permite pasar objetos de datos entre pantallas de forma sencilla.
    id("kotlin-parcelize")
}

// --- LECTURA DE CLAVES SECRETAS ---
// Este bloque busca el archivo local.properties (que no se sube a control de versiones)
// para cargar claves secretas, como nuestra API Key de Gemini.
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(FileInputStream(localPropertiesFile))
}

// --- CONFIGURACIÓN DE ANDROID ---
android {
    namespace = "com.example.appfitnes"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.appfitnes"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // ¡IMPORTANTE! Aquí creamos una variable accesible desde nuestro código (BuildConfig.GEMINI_API_KEY)
        // que contiene el valor de la clave que hemos leído de local.properties. Es la forma segura de manejar secretos.
        buildConfigField("String", "GEMINI_API_KEY", localProperties.getProperty("GEMINI_API_KEY"))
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    // Habilitamos la generación del archivo BuildConfig para poder acceder a la clave de API.
    buildFeatures {
        buildConfig = true
    }
}

// --- DEPENDENCIAS ---
// Aquí declaramos todas las librerías externas que nuestra aplicación necesita.
dependencies {

    // Librerías estándar de Android para compatibilidad y componentes de UI.
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // --- Librerías para Red (WGER API) ---
    // El cliente de red que nos permite hacer llamadas a APIs.
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    // El conversor que transforma las respuestas JSON de la API en nuestros objetos Kotlin.
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    // Un "interceptor" que nos permite ver las llamadas de red en Logcat para depurar.
    implementation("com.squareup.okhttp3:logging-interceptor:4.9.3")

    // --- Librerías para Base de Datos Local ---
    // La librería principal de Room para gestionar la base de datos SQLite.
    implementation("androidx.room:room-runtime:2.6.1")
    // El compilador que procesa nuestras clases Dao y Entity.
    kapt("androidx.room:room-compiler:2.6.1")
    // Extensiones de Kotlin para usar corrutinas con Room.
    implementation("androidx.room:room-ktx:2.6.1")

    // --- Librería para Inteligencia Artificial ---
    // El SDK oficial de Google para conectar nuestra app con la API de Gemini.
    implementation("com.google.ai.client.generativeai:generativeai:0.5.0")
}