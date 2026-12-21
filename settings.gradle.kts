pluginManagement {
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

rootProject.name = "altcraft-kmp-sdk"

include(":altcraft-core")
include(":altcraft-push")
include(":altcraft-target")
include(":altcraft-profile")
include(":altcraft-inapp")
include(":example:shared")
include(":example:androidApp")
