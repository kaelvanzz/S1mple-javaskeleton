rootProject.name = "bedrock-skeleton"

include("common")
include("bukkit")
include("fabric")
include("neoforge")

pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.fabricmc.net/")
    }
    plugins {
        id("net.neoforged.gradle.userdev") version "7.1.38" apply false
        id("fabric-loom") version "1.13.3" apply false
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}
