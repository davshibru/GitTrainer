pluginManagement {
    includeBuild("build-logic")

    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Git Trainer"
include(":app")
include(":features:sandbox:domain")
include(":features:sandbox:presentation")
include(":features:sandbox:demo")
include(":widgets:terminal-input")
include(":widgets:git-graph-viewer")
include(":shared:core-essentials")
include(":shared:core-android")
include(":shared:core-presentation")
include(":shared:core-presentation-test")
include(":shared:git-engine")
