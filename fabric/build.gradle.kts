plugins {
    id("fabric-loom") version "1.9.2"
    id("maven-publish")
}

val minecraftVersion: String by properties
val loaderVersion: String by properties

val fabricApiVersion = "0.101.0+1.21"

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings(loom.officialMojangMappings())

    modImplementation("net.fabricmc:fabric-loader:$loaderVersion")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")

    implementation(project(":common"))

    implementation("com.mojang:brigadier:1.2.21")
}

tasks {
    processResources {
        inputs.property("version", project.version)
        filesMatching("fabric.mod.json") {
            expand("version" to project.version)
        }
    }
}