rootProject.name = "bedrock-skeleton"

include("common")
include("platform")
include("bukkit")
include("leaves")
include("purpur")
// include("fabric")
// include("forge")
// include("neoforge")
// include("quilt")

pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.fabricmc.net/")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}