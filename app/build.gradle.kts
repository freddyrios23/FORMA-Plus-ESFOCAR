
plugins {
    // Configura la aplicación Android.
    alias(libs.plugins.android.application)

    // Permite utilizar Kotlin con Jetpack Compose.
    alias(libs.plugins.kotlin.compose)

    // Permite generar el código necesario para Room.
    alias(libs.plugins.ksp)
}

android {
    namespace = "cl.duoc.esfocar"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "cl.duoc.esfocar"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                // Desactivamos temporalmente R8 para evitar
                // el problema de memoria durante la compilación.
                enable = false

                packageScope = setOf(
                    "androidx.**",
                    "kotlin.**",
                    "kotlinx.**"
                )
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    // Dependencias originales de Jetpack Compose.
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // ViewModels desde Compose.
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // Room: persistencia local mediante SQLite.
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Retrofit: conexión con nuestra API REST.
    implementation("com.squareup.retrofit2:retrofit:2.11.0")

    // Convierte las respuestas JSON en objetos Kotlin.
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // Cliente HTTP para realizar las peticiones.
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Dependencias de pruebas.
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // Herramientas de depuración.
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Retrofit: comunicación con nuestro backend Spring Boot.
    implementation("com.squareup.retrofit2:retrofit:2.11.0")

    // Convierte las respuestas JSON en objetos Kotlin.
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // Cliente HTTP para gestionar las conexiones.
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
