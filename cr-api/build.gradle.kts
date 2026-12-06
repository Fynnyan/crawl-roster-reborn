import com.github.gradle.node.pnpm.task.PnpmTask
import org.gradle.kotlin.dsl.register

plugins {
    alias(libs.plugins.nodeGradle)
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