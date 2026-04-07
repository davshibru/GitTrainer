import org.gradle.api.tasks.testing.Test

plugins {
    id("gittrainer.android.library")
}

android {
    namespace = "com.spatialforge.gittrainer.shared.core.presentation.test"
}

dependencies {
    api(project(":shared:core-presentation"))
    api(project(":shared:core-essentials"))

    api(libs.coroutines.test)
    api(libs.mockk)
    api(libs.junit.jupiter.api)

    runtimeOnly(libs.junit.jupiter.engine)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
