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
    constraints {
        implementation(libs.jackson3.core) {
            because(
                "GHSA-2m67-wjpj-xhg9, GHSA-6v53-7c9g-w56r, GHSA-72hv-8253-57qq, " +
                    "GHSA-7hhh-6rmp-j9qf, GHSA-p6pp-m3f8-5c89, GHSA-r7wm-3cxj-wff9",
            )
        }
        implementation(libs.jackson3.databind) {
            because(
                "GHSA-3pjw-73gf-8qr5, GHSA-5gvw-p9qm-jgwh, GHSA-5hh8-q8hv-fr38, " +
                    "GHSA-9fxm-vc8v-hj55, GHSA-cxp5-3px4-pw24, GHSA-gx83-3vf8-gh7j, " +
                    "GHSA-hgj6-7826-r7m5, GHSA-j3rv-43j4-c7qm, GHSA-q4xh-88c3-wmh7, " +
                    "GHSA-rcqc-6cw3-h962, GHSA-rmj7-2vxq-3g9f, GHSA-vvgp-rfg2-7rr6, " +
                    "GHSA-wjgm-6hv5-3cvf, GHSA-wv8q-qhhj-9h54",
            )
        }
        implementation(libs.lz4.java) {
            because("GHSA-mcr4-qmvw-px4g, GHSA-gm45-99xc-r7wv, GHSA-343h-94h5-c4wr, GHSA-48mj-8f7c-7qfm")
        }
        implementation(libs.snappy.java) {
            because("GHSA-gwq9-9ffj-mvrv, GHSA-q233-g92q-qxp6, GHSA-xqrx-qh46-34m7")
        }
    }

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
