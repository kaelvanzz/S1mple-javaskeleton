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
        maven("https://maven.quiltmc.org/repository/quilt/")
    }
    plugins {
        id("fabric-loom") version "1.9.2" apply false
        id("net.neoforged.gradle.userdev") version "7.0.142" apply false
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}