plugins {
    id("fabric-loom") version "1.13.3"
}

val minecraftVersion: String by properties
val loaderVersion: String by properties

repositories {
    maven("https://maven.fabricmc.net/")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:$loaderVersion")
    modImplementation("net.fabricmc.fabric-api:fabric-command-api-v2:2.4.5+129f1f4cb0")
    modImplementation("net.fabricmc.fabric-api:fabric-lifecycle-events-v1:2.6.14+129f1f4cb0")
}

sourceSets.main {
    java.srcDir(rootProject.file("common/src/main/java"))
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }
}

tasks.jar {
    archiveBaseName.set("BedrockSkeleton-Fabric")
}

tasks.remapJar {
    archiveBaseName.set("BedrockSkeleton-Fabric")
}

tasks.remapJar {
    archiveBaseName.set("BedrockSkeleton-Fabric")
}
