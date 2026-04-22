package com.spatialforge.gittrainer.buildlogic

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

internal object BuildLogicConstants {
    const val compileSdk = 36
    const val minSdk = 26
    const val targetSdk = 36
    const val testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    val jvmTarget = JvmTarget.JVM_17
}
