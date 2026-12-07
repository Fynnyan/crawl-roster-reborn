buildscript {
    dependencies {
        // need to fixed here, must match the version in libs.versions.toml
        classpath("com.h2database:h2:2.5.252")
    }
}

plugins {
    alias(libs.plugins.kotlin.jvm)
    kotlin("plugin.spring") version libs.versions.kotlin
    kotlin("kapt") version libs.versions.kotlin
    alias(libs.plugins.springBoot)
    alias(libs.plugins.springDependencyManagement)
    alias(libs.plugins.flywayPlugin)
    alias(libs.plugins.jooqPlugin)

}

repositories {
    mavenCentral()
}

group = "org.codecranachan"
version = "0.1"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

val dbGeneratedDir = "${project.layout.projectDirectory}/generated/db"
val dbJdbc = "jdbc:h2:file:${dbGeneratedDir}/db"
val dbSchema = "crawl_roster"
val dbUser = "cr_db_user"
val dbPw = ""

flyway {
    url = dbJdbc
    user = dbUser
    password = dbPw
    schemas = arrayOf(dbSchema)
    createSchemas = true
}

jooq {
    configuration {
        jdbc {
            url = dbJdbc
            user = dbUser
            password = dbPw
            driver = "org.h2.Driver"
        }
        generator {
            name = "org.jooq.codegen.KotlinGenerator"
            target {
                packageName = "${project.group}.roster.jooq"
            }
            database {
                name = "org.jooq.meta.h2.H2Database"
                inputSchema = dbSchema
                excludes = "flyway_schema_history"
                forcedTypes {
                    // enum converter for the player.spoken_languages column that uses varchar instead of enum
                    // as h2 doesn't support the enum array type.
                    forcedType {
                        userType = "org.codecranachan.roster.jooq.enums.Language[]"
                        converter =
                            """
                            |org.jooq.Converter.ofNullable(
                            |Array<String>::class.java, Array<org.codecranachan.roster.jooq.enums.Language?>::class.java,
                            |{ stringArr -> stringArr.map(org.codecranachan.roster.jooq.enums.Language::valueOf).toTypedArray()},
                            |{ enumArr -> enumArr.mapNotNull { it?.getLiteral() }.toTypedArray() }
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

tasks.withType<Test> {
    useJUnitPlatform()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-h2console")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.springframework.boot:spring-boot-starter-jooq")
    implementation("org.springframework.boot:spring-boot-starter-restclient")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-authorization-server")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("tools.jackson.module:jackson-module-kotlin")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    runtimeOnly("com.h2database:h2")
    kapt("org.springframework.boot:spring-boot-configuration-processor")
    testImplementation("org.springframework.boot:spring-boot-starter-flyway-test")
    testImplementation("org.springframework.boot:spring-boot-starter-jooq-test")
    testImplementation("org.springframework.boot:spring-boot-starter-restclient-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-oauth2-authorization-server-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation(kotlin("test"))
}

