plugins {
    `kotlin-dsl`
}

group = "com.spatialforge.gittrainer.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
}

gradlePlugin {
    plugins {
        create("androidApplication") {
            id = "com.spatialforge.gittrainer.android.application"
            implementationClass = "com.spatialforge.gittrainer.buildlogic.AndroidApplicationConventionPlugin"
        }
        create("androidLibrary") {
            id = "com.spatialforge.gittrainer.android.library"
            implementationClass = "com.spatialforge.gittrainer.buildlogic.AndroidLibraryConventionPlugin"
        }
        create("androidCompose") {
            id = "com.spatialforge.gittrainer.android.compose"
            implementationClass = "com.spatialforge.gittrainer.buildlogic.AndroidComposeConventionPlugin"
        }
        create("kotlinLibrary") {
            id = "com.spatialforge.gittrainer.kotlin.library"
            implementationClass = "com.spatialforge.gittrainer.buildlogic.KotlinLibraryConventionPlugin"
        }
    }
}
