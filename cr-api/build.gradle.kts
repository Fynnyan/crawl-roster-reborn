import com.github.gradle.node.pnpm.task.PnpmTask

plugins {
    alias(libs.plugins.nodeGradle)
}

val apiInputs = files(
    fileTree("src"),
    file("redocly.yaml"),
    file("package.json"),
    file("pnpm-lock.yaml"),
)
val apiYamlFile = layout.buildDirectory.file("cr-api.yaml")

tasks.register<PnpmTask>("bundle-api") {
    description = "Bundle the api into one file"
    group = "scripts"
    args.set(listOf("run", "bundle-api"))

    inputs.files(apiInputs)
    outputs.file(apiYamlFile)
}

tasks.register<PnpmTask>("lint-api") {
    description = "Lint the bundled api file"
    group = "scripts"
    dependsOn("bundle-api")
    args.set(listOf("run", "lint-api"))

    inputs.files(apiInputs)
    inputs.file(apiYamlFile)
    // lint task only prints to stdout, create a file for the gradle build cache.
    val lintMarker = layout.buildDirectory.file("lint-api.success")
    outputs.file(lintMarker)
    doLast { lintMarker.get().asFile.apply { writeText("success") } }
}

tasks.register<PnpmTask>("generate-client") {
    description = "Generate TypeScript client code"
    group = "scripts"
    dependsOn("lint-api")
    args.set(listOf("run", "generate-client"))

    inputs.files(apiInputs)
    inputs.file(apiYamlFile)
    outputs.file(layout.buildDirectory.file("cr-api.ts"))
}

tasks.register("build-api") {
    description = "Run all necessary steps to build the api spec"
    group = "scripts"
    dependsOn("bundle-api", "lint-api", "generate-client")
}