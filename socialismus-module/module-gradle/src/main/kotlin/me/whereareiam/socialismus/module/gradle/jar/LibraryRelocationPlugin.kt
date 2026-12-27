package me.whereareiam.socialismus.module.gradle.jar

import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.exclude
import org.gradle.kotlin.dsl.withType

/**
 * Names the libraries in a shaded jar as Socialismus names them, and leaves out the ones it provides, so a module and the
 * Socialismus that loads it mean the same classes.
 */
class LibraryRelocationPlugin : Plugin<Project> {
    override fun apply(project: Project): Unit = with(project) {
        pluginManager.apply("com.gradleup.shadow")

        // Socialismus provides Configura, and what Configura brings, at runtime. A dependency that brings it too, such as
        // Chassis, must not ship a second copy of its classes in the jar.
        pluginManager.withPlugin("java") {
            configurations.named("runtimeClasspath") { exclude(group = "me.whereareiam", module = "configura") }
        }

        tasks.withType<ShadowJar>().configureEach {
            // A service file is named after its contract, so it follows the contract's relocation, such as Attache's.
            mergeServiceFiles()
            Relocations.entries.forEach { relocate(it.pattern, it.relocatedPattern) }
            relocate("org.bstats", "me.whereareiam.socialismus.library.bStats")
            // The descriptor of a library's Java module names packages the jar relocated.
            exclude("module-info.class", "META-INF/versions/*/module-info.class")
            relocate("com.fasterxml.jackson", "me.whereareiam.socialismus.library.jackson")
            relocate("com.google.common", "me.whereareiam.socialismus.library.guava")
            relocate("com.google.inject", "me.whereareiam.socialismus.library.guice")

            dependencies {
                PROVIDED.forEach { exclude(dependency("$it:.*")) }
            }
        }
    }

    private companion object {
        /**
         * What Socialismus or the server has already, as patterns of `group:name`.
         */
        val PROVIDED = listOf(
            "com.google.inject:guice",
            "org.jetbrains:annotations",
            "me.whereareiam:configura",
            "me.whereareiam.configura.feature:extension",
            "me.whereareiam.configura.feature:extension-api",
            "me.whereareiam.configura.feature:postprocess",
            "me.whereareiam.configura.feature:postprocess-api",
            "me.whereareiam.configura.feature:polymorphic",
            "me.whereareiam.configura.feature:polymorphic-api",
            "me.whereareiam:commandant.*",
            "me.whereareiam.conditia:conditia-(api|common|adapter-configura)",
            "me.whereareiam:keystone-.*",
            "me.whereareiam.semantica:.*",
            "net.kyori:adventure-api",
            "net.kyori:adventure-text-minimessage",
            "net.kyori:adventure-text-serializer-legacy",
            "net.kyori:adventure-text-serializer-plain",
            "net.kyori:adventure-text-serializer-gson"
        )
    }
}
