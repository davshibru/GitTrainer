plugins {
    `kotlin-dsl`
}

group = "com.spatialforge.gittrainer.buildlogic"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

dependencies {
    implementation(libs.android.gradle.plugin)
    implementation(libs.kotlin.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "gittrainer.android.library"
            implementationClass =
                "com.spatialforge.gittrainer.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("androidFeatureCompose") {
            id = "gittrainer.android.feature.compose"
            implementationClass =
                "com.spatialforge.gittrainer.buildlogic.AndroidFeatureComposeConventionPlugin"
        }
    }
}
