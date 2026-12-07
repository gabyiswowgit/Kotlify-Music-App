plugins {
    kotlin("jvm") version "2.4.21"
    application
}

group = "ie.setu"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("tools.jackson.core:jackson-databind:3.3.0")
    implementation("tools.jackson.module:jackson-module-kotlin:3.3.0")
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("MainKt")
}

tasks.test {
    useJUnitPlatform()
}

tasks.register("projectInfo") {
    group = "help"
    description = "Prints basic information about the project."
    doLast {
        println("Project: ${project.name}")
        println("Version: ${project.version}")
        println("Group: ${project.group}")
        println("Java: ${System.getProperty("java.version")}")
    }
}
