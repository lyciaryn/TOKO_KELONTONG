plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Alamat server untuk build debug. Default 10.0.2.2 = localhost laptop, hanya untuk EMULATOR.
// Untuk HP asli, tambahkan di local.properties (file itu tidak ikut ke Git), contoh:
//   base.url=http://192.168.20.143:8000/api/
// Harus diawali http:// dan diakhiri "/". IP-nya harus juga terdaftar di network_security_config.xml.
val baseUrl: String = providers
    .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText
    .orElse("")
    .get()
    .lineSequence()
    .map { it.trim() }
    .firstOrNull { it.startsWith("base.url=") }
    ?.removePrefix("base.url=")
    ?.trim()
    ?.takeIf { it.isNotEmpty() }
    ?: "http://10.0.2.2:8000/api/"

android {
    namespace = "com.example.toko_kelontong"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.toko_kelontong"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("String", "BASE_URL", "\"$baseUrl\"")
        }
        release {
            buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8000/api/\"")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    // Splash sistem (Android 12+ dan versi lama) yang menyambung ke animasi splash Compose
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)

    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)

    // Scan barcode lewat kamera (Google Code Scanner, tanpa izin kamera)
    implementation(libs.play.services.code.scanner)
    // Baca kode QR dari foto/poster QRIS yang dipilih dari galeri (modelnya diunduh lewat Play services)
    implementation(libs.play.services.mlkit.barcode.scanning)

    // Pemindai barcode kasir yang terus terbuka: CameraX + ML Kit.
    // ML Kit-nya memakai library play-services-mlkit-barcode-scanning di atas.
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
