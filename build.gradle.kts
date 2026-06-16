plugins {
    id("com.github.johnrengelman.shadow") version "8.1.1" apply false
    id("io.github.goooler.shadow") version "8.1.7" apply false
}

val gameVersion: String by properties
val modVersion: String = project.properties["modVersion"]?.toString() ?: "1.0.0"

allprojects {
    group = "com.bedrockskeleton"
    version = modVersion

    repositories {
        mavenCentral()
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.fabricmc.net/")
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

subprojects {
    apply(plugin = "java")

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }

    tasks.withType<Jar> {
        archiveBaseName.set(project.name)
        archiveClassifier.set("")
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}

configure(subprojects.filter {
    listOf("bukkit", "fabric").contains(it.name)
}) {
    apply(plugin = "maven-publish")
}