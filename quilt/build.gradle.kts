plugins {
    id("fabric-loom") version "1.9.2"
    id("maven-publish")
}

val minecraftVersion: String by properties

loom {
    accessWidenerPath = file("src/main/resources/bedrockskeleton.accesswidener")
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings(loom.officialMojangMappings())
    modImplementation("org.quiltmc:quilt-loader:0.29.0")
    modImplementation("org.quiltmc:quilt-base-api:0.7.0")
    modImplementation("net.fabricmc.fabric-api:fabric-api:0.101.0+1.21")
    implementation(project(":platform"))
    implementation("com.mojang:brigadier:1.2.21")
}

tasks {
    processResources {
        inputs.property("version", project.version)
        filesMatching("quilt.mod.json") { expand("version" to project.version) }
    }
    jar { archiveBaseName.set("BedrockSkeleton-Quilt") }
}