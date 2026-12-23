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
rootProject.name = "MJ Hub"
include(":app", ":player", ":files", ":gallery")
project(":player").projectDir = file("modules/player")
project(":files").projectDir = file("modules/files")
project(":gallery").projectDir = file("modules/gallery")
