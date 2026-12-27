package me.whereareiam.socialismus.module.gradle

import me.whereareiam.attache.plugin.gradle.extension.AttacheExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

/**
 * A project whose classes a module's jar brings, `me.whereareiam.socialismus.module-part`. It compiles against the module
 * API of the Socialismus the plugin belongs to, and may name libraries Socialismus downloads for the module with
 * `attache(...)`.
 */
class ModulePartPlugin : Plugin<Project> {
    override fun apply(project: Project): Unit = with(project) {
        pluginManager.apply("java-library")
        pluginManager.apply("me.whereareiam.attache")

        extensions.configure<AttacheExtension>("attache") { downloadLikeSocialismus() }

        dependencies {
            val api = "me.whereareiam.socialismus.module:api:${Versions.socialismus}"
            add("compileOnly", api)
            add("testImplementation", api)
        }

        // Configura reads a settings record through its constructor also where the jar was turned into plain classes for
        // Java 11.
        tasks.withType<JavaCompile>().configureEach { options.compilerArgs.add("-parameters") }
    }
}
