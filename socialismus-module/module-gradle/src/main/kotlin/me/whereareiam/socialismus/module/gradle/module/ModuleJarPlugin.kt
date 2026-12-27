package me.whereareiam.socialismus.module.gradle.module

import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import me.whereareiam.socialismus.module.gradle.Versions
import me.whereareiam.socialismus.module.gradle.jar.DowngradeExtension
import me.whereareiam.socialismus.module.gradle.jar.LibraryRelocationPlugin
import me.whereareiam.socialismus.module.gradle.jar.downgradeJar
import org.apache.tools.ant.filters.ReplaceTokens
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.filter
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register

/**
 * Turns the shaded jar of a project into a module's: named after the module, with a filled `module.yml`, checked exports,
 * and classes a server on Java 11 runs, as the BUKKIT jar does.
 */
class ModuleJarPlugin : Plugin<Project> {
    override fun apply(project: Project): Unit = with(project) {
        apply<LibraryRelocationPlugin>()

        val module = extensions.create<SocialismusModuleExtension>("socialismusModule")
        module.version.convention(provider { Versions.comparable(version.toString()) })

        checkExports(this, module)
        fillDescriptor(this, module)

        val downgrade = extensions.create<DowngradeExtension>("downgrade")
        downgradeJar("shadowJar", downgrade)
    }

    private fun checkExports(project: Project, module: SocialismusModuleExtension) = with(project) {
        val main = extensions.getByType<SourceSetContainer>().named("main")
        val check = tasks.register<CheckModuleExports>("checkModuleExports") {
            exports.set(module.exports)
            classpath.from(
                main.map { it.output.classesDirs },
                configurations.named("compileClasspath"),
                configurations.named("runtimeClasspath")
            )
            report.set(layout.buildDirectory.file("module-exports/exports.txt"))
        }

        tasks.named<ShadowJar>("shadowJar") {
            dependsOn(check)
            archiveBaseName.set(module.name)
            archiveClassifier.set("")
        }
    }

    private fun fillDescriptor(project: Project, module: SocialismusModuleExtension) = with(project) {
        val tokens = mapOf("projectName" to module.name, "projectVersion" to module.version, "host" to module.host)
        val moduleExports = module.exports

        tasks.named<Copy>("processResources") {
            tokens.forEach { (token, value) -> inputs.property("module.$token", value) }
            inputs.property("module.exports", moduleExports)

            filesMatching("module.yml") {
                filter<ReplaceTokens>("tokens" to tokens.mapValues { it.value.get() })
            }

            // The exports come from socialismusModule { exports }, checked by checkModuleExports, never from the file itself.
            doLast {
                val descriptor = destinationDir.resolve("module.yml")
                if (!descriptor.isFile) return@doLast

                val text = descriptor.readText()
                if (Regex("(?m)^exports:").containsMatchIn(text))
                    throw GradleException("module.yml lists exports; declare them in socialismusModule { exports } instead")

                val exports = moduleExports.get()
                if (exports.isEmpty()) return@doLast

                descriptor.writeText(text.trimEnd() + "\nexports: [" + exports.joinToString(", ") + "]\n")
            }
        }
    }
}
