plugins {
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

val paperApiVersion: String by properties
val leavesVersion: String by properties

repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:$paperApiVersion")
    if (leavesVersion != "none") {
        compileOnly("org.cadixdev.leaves:leaves-api:$leavesVersion")
    }

    implementation(project(":common"))

    implementation("org.bstats:bstats-bukkit:3.0.2")
}

tasks {
    shadowJar {
        archiveBaseName.set("BedrockSkeleton")
        archiveClassifier.set("")
        relocate("com.bedrockskeleton", "com.bedrockskeleton.lib")
        dependencies {
            include(project(":common"))
        }
    }

    build {
        dependsOn(shadowJar)
    }
}