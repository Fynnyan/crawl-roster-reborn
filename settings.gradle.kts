pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "crawl-roster"

include("docs")
include("cr-api")
include("cr-be")
include("cr-web")
