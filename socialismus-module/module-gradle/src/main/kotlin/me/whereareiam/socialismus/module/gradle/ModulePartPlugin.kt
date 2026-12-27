package me.whereareiam.socialismus.module.gradle

import me.whereareiam.attache.plugin.gradle.extension.AttacheExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedComponentResult
import org.gradle.api.artifacts.result.ResolvedDependencyResult
import org.gradle.api.attributes.Category
import org.gradle.api.attributes.Usage
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.named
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
            add("compileOnly", MODULE_API)
            add("testImplementation", MODULE_API)
        }
        testWithProvidedLibraries(project)

        // Configura reads a settings record through its constructor also where the jar was turned into plain classes for
        // Java 11.
        tasks.withType<JavaCompile>().configureEach { options.compilerArgs.add("-parameters") }
    }
    /**
     * Gives tests the libraries Socialismus provides to a module, such as Configura, with what those need themselves. The
     * module API names them for compilation alone, since a server has them.
     */
    private fun testWithProvidedLibraries(project: Project) = with(project) {
        val provided = configurations.create("socialismusProvided") {
            isCanBeConsumed = false
            dependencies.add(project.dependencies.create(MODULE_API))
            attributes { attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_API)) }
        }

        configurations.named("testRuntimeOnly") {
            dependencies.addAllLater(provided.incoming.resolutionResult.rootComponent.map { root -> libraries(project, root) })
        }
    }

    private fun libraries(project: Project, root: ResolvedComponentResult): List<Dependency> {
        val seen = linkedSetOf<ResolvedComponentResult>()
        fun visit(component: ResolvedComponentResult) {
            if (!seen.add(component)) return
            component.dependencies.filterIsInstance<ResolvedDependencyResult>().filterNot { it.isConstraint }.forEach { visit(it.selected) }
        }
        visit(root)

        return seen.filterNot(::isPlatform).map { it.id }.filterIsInstance<ModuleComponentIdentifier>()
            .map { project.dependencies.create("${it.group}:${it.module}:${it.version}") }
    }

    // A bill of materials, which only names versions.
    private fun isPlatform(component: ResolvedComponentResult): Boolean = component.variants.any { variant ->
        variant.attributes.keySet()
            .filter { it.name == Category.CATEGORY_ATTRIBUTE.name }
            .any { variant.attributes.getAttribute(it).toString().endsWith("platform") }
    }

    private companion object {
        val MODULE_API = "me.whereareiam.socialismus.module:api:${Versions.socialismus}"
    }
}
