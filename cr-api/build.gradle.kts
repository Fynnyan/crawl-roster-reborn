import com.github.gradle.node.pnpm.task.PnpmTask
import org.gradle.kotlin.dsl.register

plugins {
    alias(libs.plugins.nodeGradle)
}

node {
    download = false
    version = libs.versions.node

    // Specifies whether it is acceptable to communicate with the Node.js repository over an insecure HTTP connection.
    allowInsecureProtocol = false

    // using nvm on win leads to an issue as the default pnpm/npm.cmd file is not present in the linked dir
    // they have and exe that handle the invocations.
    npmCommand = if(isWinOS()) "npm.exe" else "npm"
    pnpmCommand = if(isWinOS()) "pnpm.exe" else "pnpm"
}

tasks.register<PnpmTask>("bundle-api") {
    description = "Bundle the api into one file"
    group = "scripts"
    args.set(listOf("run", "bundle-api"))
}

tasks.register<PnpmTask>("lint-api") {
    description = "Lint the bundled api file"
    group = "scripts"
    dependsOn("bundle-api")
    args.set(listOf("run", "lint-api"))
}

tasks.register<PnpmTask>("generate-client") {
    description = "Generate TypeScript client code"
    group = "scripts"
    dependsOn("lint-api")
    args.set(listOf("run", "generate-client"))
}

tasks.register<Delete>("clean") {
    delete = setOf(layout.buildDirectory)
}

fun isWinOS() = System.getProperty("os.name").startsWith("Windows", ignoreCase = true)