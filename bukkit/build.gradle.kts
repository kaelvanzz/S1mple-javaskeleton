plugins {
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

val paperApiVersion: String by properties

repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:$paperApiVersion")

    implementation(project(":common"))

    implementation("org.bstats:bstats-bukkit:3.0.2")
}

tasks {
    shadowJar {
        archiveBaseName.set("BedrockSkeleton-Bukkit")
        archiveClassifier.set("")
        dependencies {
            include(project(":common"))
            include(dependency("org.bstats:bstats-bukkit:3.0.2"))
        }
    }

    build {
        dependsOn(shadowJar)
    }

    jar {
        archiveBaseName.set("BedrockSkeleton-Bukkit")
    }
}