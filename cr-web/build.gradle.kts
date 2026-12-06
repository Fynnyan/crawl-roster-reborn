import com.github.gradle.node.pnpm.task.PnpmTask

plugins {
    alias(libs.plugins.nodeGradle)
}

val scripts = mapOf(
    "dev" to "Start the dev server",
    "build" to "Compile and build",
    "lint" to "Lint",
)

scripts.forEach { (name, desc) ->
    tasks.register<PnpmTask>(name) {
        description = desc
        group = "scripts"
        args.set(listOf("run", name))
    }
}

