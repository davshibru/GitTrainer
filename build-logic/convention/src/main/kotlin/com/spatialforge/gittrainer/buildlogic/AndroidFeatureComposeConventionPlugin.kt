package com.spatialforge.gittrainer.buildlogic

import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType

class AndroidFeatureComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("gittrainer.android.library")
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            extensions.configure<LibraryExtension> {
                buildFeatures {
                    compose = true
                }
            }

            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

            dependencies.add(
                "implementation",
                dependencies.platform(libs.findLibrary("androidx.compose.bom").get())
            )
            dependencies.add("implementation", libs.findLibrary("androidx.core.ktx").get())
            dependencies.add("implementation", libs.findLibrary("androidx.compose.ui").get())
            dependencies.add("implementation", libs.findLibrary("androidx.compose.ui.graphics").get())
            dependencies.add(
                "implementation",
                libs.findLibrary("androidx.compose.ui.tooling.preview").get()
            )
            dependencies.add("implementation", libs.findLibrary("androidx.compose.material3").get())
            dependencies.add(
                "debugImplementation",
                libs.findLibrary("androidx.compose.ui.tooling").get()
            )
        }
    }
}
