plugins {
    id("net.neoforged.gradle.userdev") version "7.0.142"
    id("maven-publish")
}

val gameVersion: String by properties
val neoforgeVersion: String by properties

repositories {
    maven {
        url = uri("https://maven.neoforged.net/releases")
        content { includeGroup("net.neoforged") }
    }
}

loom {
    accessWidenerPath.set(file("src/main/resources/bedrockskeleton.accesswidener"))
}

dependencies {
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
        archiveBaseName.set("BedrockSkeleton-Forge")
    }
}