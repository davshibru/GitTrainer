plugins {
    id("gittrainer.android.feature.compose")
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.spatialforge.gittrainer.features.sandbox.presentation"
}

dependencies {
    implementation(project(":features:sandbox:domain"))
    implementation(project(":shared:core-presentation"))
    implementation(project(":shared:git-engine"))
    implementation(project(":widgets:git-graph-viewer"))
    implementation(project(":widgets:terminal-input"))

    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.hilt.android)

    ksp(libs.hilt.compiler)
}
