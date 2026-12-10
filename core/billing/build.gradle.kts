plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.tarot.of.moon.core.billing"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":core:domain"))
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.google.play.billing.ktx)
    constraints {
        implementation(libs.androidx.fragment) {
            because("Upgrade outdated transitive androidx.fragment:1.1.0 from Play Services")
        }
    }
    testImplementation(libs.junit)
}
