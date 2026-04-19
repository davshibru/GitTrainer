plugins {
    id("gittrainer.android.library")
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.spatialforge.gittrainer.shared.core.android"

    buildFeatures {
        compose = true
    }
}

dependencies {
    api(project(":shared:core-essentials"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.hilt.android)
    implementation(libs.timber)

    ksp(libs.hilt.compiler)
}
