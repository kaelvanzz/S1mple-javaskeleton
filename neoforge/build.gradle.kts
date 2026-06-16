plugins {
    id("net.neoforged.gradle.userdev") version "7.0.142"
    id("maven-publish")
}

val minecraftVersion: String by properties
val neoforgeVersion: String by properties
val gameVersion: String by properties

repositories {
    maven {
        url = uri("https://maven.neoforged.net/releases")
        content { includeGroup("net.neoforged") }
    }
}

dependencies {
    runtimeOnly("net.neoforged:fancymod:$neoforgeVersion:dev")
    minecraft("com.mojang:minecraft:$gameVersion")
    mappings(loom.officialMojangMappings())
    modImplementation("net.neoforged:neoforge:$neoforgeVersion")
    implementation(project(":platform"))
    implementation("com.mojang:brigadier:1.2.21")
}

tasks {
    processResources {
        inputs.property("version", project.version)
        filesMatching("META-INF/neoforged.mods.toml") {
            expand("version" to project.version)
        }
    }
    jar {
        archiveBaseName.set("BedrockSkeleton-NeoForge")
    }
}