plugins {
    id("net.neoforged.gradle.userdev") version "7.0.142"
    id("maven-publish")
}

val minecraftVersion: String by properties
val neoforgeVersion: String by properties

repositories {
    maven {
        url = uri("https://maven.neoforged.net/releases")
        content {
            includeGroup("net.neoforged")
        }
    }
}

loom {
    accessWidenerPath = file("src/main/resources/bedrockskeleton.accesswidener")
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings(loom.officialMojangMappings())

    modImplementation("net.neoforged:neoforge:$neoforgeVersion")

    implementation(project(":common"))

    implementation("com.mojang:brigadier:1.2.21")
}

tasks {
    processResources {
        inputs.property("version", project.version)
        filesMatching("META-INF/neoforged.mods.toml") {
            expand("version" to project.version)
        }
    }
}

tasks.withType<Jar> {
    manifest {
        attributes(
            "MixinConfigs" to "bedrockskeleton.mixin.common.json"
        )
    }
}