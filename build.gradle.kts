import com.github.gradle.node.NodeExtension

plugins {
    alias(libs.plugins.nodeGradle) apply false
}

group = "org.codecranachan"
version = "0.1"

subprojects {
    pluginManager.withPlugin("com.github.node-gradle.node") {
        extensions.configure<NodeExtension> {
            download = false
            version = libs.versions.node
            allowInsecureProtocol = false

            // using nvm on win leads to an issue as the default pnpm/npm.cmd launchers is not present in the linked dir
            // they have an exe that handle the invocations.
            npmCommand = if (isWinOS()) "npm.exe" else "npm"
            pnpmCommand = if (isWinOS()) "pnpm.exe" else "pnpm"
        }

        tasks.register<Delete>("clean") {
            delete = setOf(layout.buildDirectory)
        }
    }
}

fun isWinOS() = System.getProperty("os.name").startsWith("Windows", ignoreCase = true)