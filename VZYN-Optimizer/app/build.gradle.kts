plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" }

android { namespace="com.vzyn.optimizer"; compileSdk=35
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    defaultConfig { applicationId="com.vzyn.optimizer"; minSdk=26; targetSdk=35; versionCode=1; versionName="1.0" }
}
dependencies { implementation("androidx.core:core-ktx:1.15.0"); implementation("androidx.activity:activity-compose:1.10.0"); implementation("androidx.compose.ui:ui:1.7.6"); implementation("androidx.compose.material3:material3:1.3.1"); implementation("androidx.compose.ui:ui-tooling-preview:1.7.6"); implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7"); implementation("dev.rikka.shizuku:api:13.1.5"); implementation("dev.rikka.shizuku:provider:13.1.5") }
