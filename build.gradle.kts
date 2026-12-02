import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

group = "no.nav.syfo"
version = "1.0"

val githubUser: String by project
val githubPassword: String by project

plugins {
    alias(libs.plugins.kotlin.jvm)
    id("java")
    alias(libs.plugins.kotlin.allopen)
    alias(libs.plugins.shadow)
    alias(libs.plugins.apollo)
    alias(libs.plugins.ktlint)
}

kotlin {
    jvmToolchain(25)
}
allOpen {
    annotation("no.nav.syfo.annotation.Mockable")
}

repositories {
    mavenCentral()
    maven(url = "https://github-package-registry-mirror.gc.nav.no/cached/maven-release")
    maven(url = "https://jitpack.io")
    maven(url = "https://repo.adeo.no/repository/maven-releases/")
    maven(url = "https://github.com/navikt/vault-jdbc")
}

dependencies {
    // Ktor server
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.jackson)
    implementation(libs.ktor.server.auth)
    implementation(libs.ktor.server.auth.jwt)
    implementation(libs.ktor.server.netty.jvm)
    implementation(libs.ktor.client.apache.jvm)
    implementation(libs.ktor.client.core.jvm)
    implementation(libs.ktor.client.cio.jvm)
    implementation(libs.ktor.client.jackson.jvm)
    implementation(libs.ktor.client.logging.jvm)
    implementation(libs.ktor.serialization.kotlinx.json)

    // API
    implementation(libs.javax.ws.rs.api)

    // Logging
    implementation(libs.slf4j.api)
    implementation(libs.logback.classic)
    implementation(libs.logstash.logback.encoder)

    // Metrics and Prometheus
    implementation(libs.micrometer.registry.prometheus)
    implementation(libs.prometheus.simpleclient.common)
    implementation(libs.prometheus.simpleclient.hotspot)
    implementation(libs.prometheus.simpleclient.pushgateway)

    // Database
    implementation(libs.postgresql)
    implementation(libs.hikaricp)
    implementation(libs.flyway.core)
    implementation(libs.flyway.database.postgresql)

    // JSON parsing
    implementation(libs.jackson.databind)
    implementation(libs.jackson.module.kotlin)
    implementation(libs.jackson.datatype.jsr310)

    // Kafka
    implementation(libs.kafka.clients)
    implementation(libs.kafka.scala) {
        exclude(group = "log4j")
    }
    implementation(libs.tms.varsel.kotlin.builder)

    // GraphQL
    implementation(libs.apollo.runtime)

    // Test
    testImplementation(kotlin("test"))
    testImplementation(libs.kluent)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.ktor.server.test.host.jvm)
    testImplementation(libs.kotest.runner.junit5.jvm)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.property)
    testImplementation(libs.kotest.assertions.ktor)
    testImplementation(libs.testcontainers.postgresql)
}

configurations.implementation {
    exclude(group = "com.fasterxml.jackson.module", module = "jackson-module-scala_2.13")
}

tasks {
    register("printVersion") {
        println(project.version)
    }

    withType<ShadowJar> {
        filesMatching("META-INF/services/**") {
            duplicatesStrategy = DuplicatesStrategy.INCLUDE
        }
        mergeServiceFiles()
        setProperty("zip64", true)
        manifest.attributes["Main-Class"] = "no.nav.syfo.BootstrapApplicationKt"
    }

    withType<Test> {
        useJUnitPlatform()
    }

    named("check") {
        dependsOn("ktlintCheck")
    }
}

apollo {
    service("service") {
        packageName.set("com.apollo.graphql")
    }
}
