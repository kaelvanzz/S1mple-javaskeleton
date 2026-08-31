val paperApiVersion: String by properties

repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:$paperApiVersion")
    implementation(project(":common"))
    implementation("com.google.code.gson:gson:2.10.1")
}

tasks {
    processResources {
        val modVersion = project.version.toString()
        inputs.property("version", modVersion)
        filesMatching("plugin.yml") {
            expand("version" to modVersion)
        }
    }

    jar {
        archiveBaseName.set("BedrockSkeleton-Bukkit")
        archiveClassifier.set("")
        from(project(":common").sourceSets.main.get().output)
        from(configurations.runtimeClasspath.get()
            .filter { it.name.startsWith("gson-") }
            .map { zipTree(it) }) {
            exclude("META-INF/**")
        }
    }
}
