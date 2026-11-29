plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.jefz.lock"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.jefz.lock"; minSdk = 26; targetSdk = 33
        // versionCode naik otomatis di setiap build GitHub supaya bisa update tanpa uninstall
        versionCode = 100 + (System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0)
        versionName = "2.4"
    }
    signingConfigs {
        create("jefz") {
            storeFile = file("../jefz.keystore"); storePassword = "jefzlock"; keyAlias = "jefz"; keyPassword = "jefzlock"
        }
    }
    buildTypes { getByName("debug") { signingConfig = signingConfigs.getByName("jefz") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
