plugins {
    id("net.neoforged.gradle.userdev") version "7.1.38"
    id("maven-publish")
}

val minecraftVersion: String by properties
val neoforgeVersion: String by properties

repositories {
    maven {
        url = uri("https://maven.neoforged.net/releases")
        content { includeGroup("net.neoforged") }
    }
    maven {
        url = uri("https://repo.mojang.com/releases/")
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {
    implementation("net.neoforged:neoforge:${neoforgeVersion}")
    implementation("com.google.code.gson:gson:2.10.1")
}

sourceSets.main {
    java.srcDir(rootProject.file("common/src/main/java"))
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
