pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        gradlePluginPortal()
        mavenCentral()
    }
}

includeBuild("build-logic")

include(
    ":common",
    ":fabric",
    ":neoforge",
)

rootProject.name = "mac-integration"
