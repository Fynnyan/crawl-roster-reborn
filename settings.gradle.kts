plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "crawl-roster-reborn"

include("docs")
include("cr-api")
include("cr-web")