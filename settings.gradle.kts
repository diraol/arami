pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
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

rootProject.name = "arami-launcher"

include(":app")
include(":core:common")
include(":core:ui")
include(":core:data")
include(":core:domain")
include(":core:systemapi")
include(":feature:home")
include(":feature:applist")
include(":feature:settings")
include(":feature:privatespace")
include(":feature:wellbeing")
