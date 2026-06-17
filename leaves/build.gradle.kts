plugins {
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

val paperApiVersion: String by properties

repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.maven.apache.org/maven2/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:$paperApiVersion")
    implementation(project(":common"))
}

tasks {
    shadowJar {
        archiveBaseName.set("BedrockSkeleton-Leaves")
        archiveClassifier.set("")
    }

    build {
        dependsOn(shadowJar)
    }

    jar {
        archiveBaseName.set("BedrockSkeleton-Leaves")
    }
}