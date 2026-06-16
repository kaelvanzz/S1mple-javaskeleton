plugins {
    id("fabric-loom") version "1.7-SNAPSHOT"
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
    modImplementation("org.quiltmc:qsl.fabric:10.0.0-beta.19")
    modImplementation("org.quiltmc:quilted-fabric-api:10.0.0-beta.19")

    implementation(project(":common"))

    implementation("com.mojang:brigadier:1.2.21")
}

tasks {
    processResources {
        inputs.property("version", project.version)
        filesMatching("quilt.mod.json") {
            expand("version" to project.version)
        }
    }
}

quilt {
    modMetadata {
        name = "Bedrock Skeleton"
        description = "Brings Bedrock Edition's high arrow accuracy to Java Edition"
        contributors += "BedrockSkeleton"
        license = "MIT"
        homepage = "https://github.com/bedrockskeleton/bedrock-skeleton"
        issues = "https://github.com/bedrockskeleton/bedrock-skeleton/issues"
    }
}