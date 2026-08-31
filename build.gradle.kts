val modVersion: String = project.properties["modVersion"]?.toString() ?: "1.2.0"

allprojects {
    group = "com.bedrockskeleton"
    version = modVersion

    repositories {
        mavenCentral()
        maven("https://maven.neoforged.net/releases")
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
}
