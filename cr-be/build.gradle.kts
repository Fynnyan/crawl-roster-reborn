buildscript {
    dependencies {
        // need to fixed here, must match the version in libs.versions.toml
        classpath("com.h2database:h2:2.5.252")
    }
}

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(ktorLibs.plugins.ktor)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.flywayPlugin)
    alias(libs.plugins.jooqPlugin)
}

group = "org.codecranachan.roster"
version = "1.0.0-SNAPSHOT"

kotlin {
    jvmToolchain(25)
}

val dbGeneratedDir = "${project.layout.projectDirectory}/generated/db"
val dbJdbc = "jdbc:h2:file:${dbGeneratedDir}/db"
val schema = "crawl_roster"
val user = "cr_db_user"
val pw = ""

flyway {
    url = dbJdbc
    user = user
    password = pw
    schemas = arrayOf(schema)
    createSchemas = true
}

jooq {
    configuration {
        jdbc {
            url = dbJdbc
            user = user
            password = pw
            driver = "org.h2.Driver"
        }
        generator {
            name = "org.jooq.codegen.KotlinGenerator"
            target {
                packageName = "${project.group}.jooq"
            }
            database {
                name = "org.jooq.meta.h2.H2Database"
                inputSchema = schema
                excludes = "flyway_schema_history"
                forcedTypes {
                    forcedType {
                        userType = "org.codecranachan.roster.jooq.enums.Language"
                        converter =
                            """
                            |org.jooq.Converter.ofNullable(
                            |String::class.java, Language::class.java,
                            |Language::valueOf, Language::getLiteral
                            |)
                            """.trimMargin()
                        includeExpression = """.*\.player\.spoken_languages"""
                    }
                }
            }
        }
    }
}
tasks["jooqCodegen"].dependsOn("flywayMigrate")


tasks.register<Delete>("clean-db") {
    delete(dbGeneratedDir)
}

application {
    mainClass = "org.codecranachan.roster.ServerKt"
}

dependencies {
    implementation(ktorLibs.client.apache5)
    implementation(ktorLibs.client.core)
    implementation(ktorLibs.serialization.kotlinx.json)
    implementation(ktorLibs.server.auth)
    implementation(ktorLibs.server.cachingHeaders)
    implementation(ktorLibs.server.callId)
    implementation(ktorLibs.server.callLogging)
    implementation(ktorLibs.server.compression)
    implementation(ktorLibs.server.config.yaml)
    implementation(ktorLibs.server.contentNegotiation)
    implementation(ktorLibs.server.core)
    implementation(ktorLibs.server.cors)
    implementation(ktorLibs.server.csrf)
    implementation(ktorLibs.server.defaultHeaders)
    implementation(ktorLibs.server.di)
    implementation(ktorLibs.server.metrics.micrometer)
    implementation(ktorLibs.server.netty)
    implementation(ktorLibs.server.requestValidation)
    implementation(ktorLibs.server.sessions)
    implementation(ktorLibs.server.statusPages)

    implementation(libs.cohort)
    implementation(libs.flaxoos.ktor.server.taskSchedulingJdbc)
    implementation(libs.logback.classic)
    implementation(libs.micrometer.registryPrometheus)

    implementation(libs.h2db)
    implementation(libs.jooq)

    testImplementation(kotlin("test"))
    testImplementation(ktorLibs.server.testHost)
    testImplementation(libs.kotest)
}