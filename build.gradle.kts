plugins {
    kotlin("jvm") version "2.4.21"
    id("org.jetbrains.dokka") version "2.2.0"
    jacoco
    id("org.jlleitschuh.gradle.ktlint") version "14.0.1"
    application
}

group = "ie.setu"
version = "5.0"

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

ktlint {
    version.set("1.8.0")
}

tasks.test {
    useJUnitPlatform()
    // report is always generated after tests run
    finalizedBy(tasks.jacocoTestReport)
}

application {
    mainClass.set("MainKt")
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "MainKt"
    }

    // Fat jar: include all runtime dependencies
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath
            .get()
            .filter { it.name.endsWith("jar") }
            .map { zipTree(it) }
    })
}

tasks.jacocoTestCoverageVerification {
    violationRules {
        rule {
            element = "PACKAGE"
            includes = listOf("model", "service")
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

tasks.register("qualityCheck") {
    group = "verification"
    description = "Runs ktlint, the tests and the coverage gate."
    dependsOn("ktlintCheck", "test", "jacocoTestCoverageVerification")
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
