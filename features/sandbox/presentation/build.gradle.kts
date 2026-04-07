plugins {
    id("gittrainer.android.feature.compose")
}

android {
    namespace = "com.spatialforge.gittrainer.features.sandbox.presentation"
}

dependencies {
    implementation(project(":features:sandbox:domain"))
}
