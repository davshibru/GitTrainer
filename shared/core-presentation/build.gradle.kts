plugins {
    id("gittrainer.android.library")
}

android {
    namespace = "com.spatialforge.gittrainer.shared.core.presentation"
}

dependencies {
    api(project(":shared:core-essentials"))

    api(libs.androidx.lifecycle.viewmodel.ktx)
    api(libs.coroutines.core)
    implementation(libs.javax.inject)
}
