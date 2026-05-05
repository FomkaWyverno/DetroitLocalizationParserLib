plugins {
    kotlin("jvm") version "2.3.10"
    `java-library`
    `maven-publish`
}

group = "ua.wyverno.localization.parser"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
    api("org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:1.8.0")
    api("org.apache.poi:poi:5.5.1")
    api("org.apache.poi:poi-ooxml:5.5.1")

    api("org.slf4j:slf4j-api:2.0.17")

    testImplementation("org.apache.logging.log4j:log4j-slf4j2-impl:2.25.4")
    testImplementation("org.apache.logging.log4j:log4j-core:2.25.4")

    testImplementation("org.junit.jupiter:junit-jupiter-api:6.0.3")
    testImplementation("org.junit.platform:junit-platform-launcher:6.0.3")
}

kotlin {
    jvmToolchain(21)
}

val sourcesJar by tasks.registering(Jar::class) {
    archiveClassifier.set("sources")
    from(sourceSets.main.get().allSource)
}

val javadocJar by tasks.registering(Jar::class) {
    archiveClassifier.set("javadoc")
    from(tasks.javadoc)
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    archiveBaseName.set("detroit-localization-parser-lib")
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])

            artifact(sourcesJar)
            artifact(javadocJar)

            groupId = project.group.toString()
            artifactId = tasks.jar.get().archiveBaseName.get()
            version = project.version.toString()
        }
    }
}