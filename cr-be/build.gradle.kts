buildscript {
    dependencies {
        // need to fixed here, must match the version in libs.versions.toml
        classpath("com.h2database:h2:2.5.252")
    }
}

plugins {
    alias(libs.plugins.kotlin.jvm)
    kotlin("plugin.spring") version libs.versions.kotlin
    alias(libs.plugins.springBoot)
    alias(libs.plugins.springDependencyManagement)
    alias(libs.plugins.flywayPlugin)
    alias(libs.plugins.jooqPlugin)
    alias(libs.plugins.openApiPlugin)
    alias(libs.plugins.kover)
}

repositories {
    mavenCentral()
}

val apiProject = project(":cr-api")

group = "org.codecranachan"
version = "0.1"

val appPackage = "${group}.roster"

val generatedDir = layout.buildDirectory.dir("generated")
val generatedSourcesDir = layout.buildDirectory.dir("generated-sources")

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

kotlin {
    sourceSets.named("main") {
        kotlin.srcDir(generatedSourcesDir.map { it.dir("open-api/kotlin") })
    }
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

tasks.named("compileKotlin") {
    dependsOn("jooqCodegen")
    dependsOn("openApiGenerate")
}

val dbMigrationsDir = layout.projectDirectory.dir("/src/main/resources/db/migration")
val buildDbDir = layout.buildDirectory.dir("database")
val dbJdbc get() = "jdbc:h2:file:${buildDbDir.get()}/db"
val dbSchema = "crawl_roster"
val dbUser = "cr_db_user"
val dbPw = ""

flyway {
    url = dbJdbc
    user = dbUser
    password = dbPw
    schemas = arrayOf(dbSchema)
    createSchemas = true
    ignoreMigrationPatterns = arrayOf("repeatable:*")
}

tasks.named("flywayMigrate") {
    inputs.files(fileTree(dbMigrationsDir))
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
                packageName = "${appPackage}.jooq"
            }
            database {
                name = "org.jooq.meta.h2.H2Database"
                inputSchema = dbSchema
                excludes = "flyway_schema_history"
                forcedTypes {
                    forcedType {
                        userType = "${appPackage}.domain.player.PlayerId"
                        converter = "${appPackage}.jooq.JooqIdConverter(PlayerId::class)"
                        includeExpression = """.*\.player_id"""
                    }
                    forcedType {
                        userType = "${appPackage}.domain.guild.GuildId"
                        converter = "${appPackage}.jooq.JooqIdConverter(GuildId::class)"
                        includeExpression = """.*\.guild_id"""
                    }
                    forcedType {
                        userType = "${appPackage}.domain.guild.GuildRoleMappingId"
                        converter = "${appPackage}.jooq.JooqIdConverter(GuildRoleMappingId::class)"
                        includeExpression = """.*\.guild_role_mapping\.mapping_id"""
                    }
                    forcedType {
                        userType = "${appPackage}.domain.discord.Snowflake"
                        converter = "${appPackage}.jooq.JooqSnowflakeConverter"
                        includeTypes = "discord_snowflake"
                    }
                    // enum converter for the player.spoken_languages column that uses varchar instead of enum
                    // as h2 doesn't support the enum array type.
                    forcedType {
                        userType = "${appPackage}.jooq.enums.Language[]"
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
            strategy {
                matchers {
                    tables {
                        table {
                            expression = """crawl_roster\..*"""
                            recordImplements = "${appPackage}.jooq.AuditColumns"
                        }
                    }
                    fields {
                        field {
                            expression = "created_at|updated_at"
                            recordMemberOverride = true
                        }
                    }
                }
            }
        }
    }
}
tasks.named("jooqCodegen"){
    dependsOn("flywayMigrate")
    inputs.files(fileTree(dbMigrationsDir))
    outputs.files(fileTree(generatedSourcesDir.map { it.dir("jooq") }))
}

openApiGenerate {
    generatorName.set("kotlin-spring")
    inputSpec.set(generatedDir.map { it.dir("open-api").file("cr-api.yaml") })
    outputDir.set(generatedSourcesDir.map { it.dir("open-api") })
    packageName.set("${appPackage}.api")

    // is validated by the redocly linter during the build process
    validateSpec.set(false)

    // generator specific options
    // see: https://github.com/OpenAPITools/openapi-generator/blob/master/docs/generators/kotlin-spring.md
    configOptions.put("sourceFolder", "kotlin")
    configOptions.put("useJackson3", "true")
    configOptions.put("useSpringBoot4", "true")
    configOptions.put("serviceInterface", "true")

    // disable the generation of redundant files and configs
    ignoreFileOverride.set(layout.projectDirectory.file("src/.open-api/.openapi-generator-ignore"))
    configOptions.put("annotationLibrary", "none")
    configOptions.put("documentationProvider", "none")
    configOptions.put("exceptionHandler", "false")
    configOptions.put("gradleBuildFile", "false")
    configOptions.put("useSwaggerUI", "false")
    generateApiTests.set(false)
    generateApiDocumentation.set(false)
    generateModelTests.set(false)
    generateModelDocumentation.set(false)
}
tasks["openApiGenerate"].dependsOn("copy-api-spec")
//tasks[""].dependsOn("openApiGenerate")

tasks.register<Copy>("copy-api-spec") {
    group = "openapi tools"
    dependsOn(apiProject.tasks["build-api"])

    from(apiProject.layout.buildDirectory.file("cr-api.yaml"))
    into(generatedDir.map { it.dir("open-api") })
}

tasks.register<Delete>("clean-db") {
    description = "Clean DB - delete the H2 build db file."
    group = "flyway"
    delete(buildDbDir)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Fix reactor bom version for discord4j in the spring dependency management.
// discord4j uses the reactor-extra:3.6.2 version that is not compatible with newer reactor-core.
// use the bom version discord4j uses.
extra["reactor-bom.version"] = "2025.0.8"

dependencies {
    implementation("org.springframework.boot:spring-boot-h2console")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.springframework.boot:spring-boot-starter-jooq")
    implementation("org.springframework.boot:spring-boot-starter-restclient")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-client")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("tools.jackson.module:jackson-module-kotlin")
    implementation(libs.discord4j)
    implementation(libs.arrow.core)

    developmentOnly("org.springframework.boot:spring-boot-devtools")

    runtimeOnly(libs.h2db)

    // Test Dependencies

    testImplementation("org.springframework.boot:spring-boot-starter-flyway-test")
    testImplementation("org.springframework.boot:spring-boot-starter-jooq-test")
    testImplementation("org.springframework.boot:spring-boot-starter-restclient-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation(libs.wiremock)
    testImplementation(libs.mockitoKotlin)
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation(kotlin("test"))
}

