plugins {
    id("gittrainer.android.library")
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.spatialforge.gittrainer.shared.core.android"
}

dependencies {
    api(project(":shared:core-essentials"))

    implementation(libs.hilt.android)
    implementation(libs.timber)

    ksp(libs.hilt.compiler)
}
