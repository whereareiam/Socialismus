package me.whereareiam.socialismus.module.gradle

import me.whereareiam.socialismus.module.gradle.module.ModuleJarPlugin
import me.whereareiam.socialismus.module.gradle.module.SocialismusModuleExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.bundling.Jar
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.named

/**
 * The project of a module's jar, `me.whereareiam.socialismus.module`. The module runs on the Socialismus the plugin belongs
 * to and every later one before the next major version, unless `socialismusModule { host }` says otherwise.
 */
class SocialismusModulePlugin : Plugin<Project> {
    override fun apply(project: Project): Unit = with(project) {
        apply<ModulePartPlugin>()
        apply<ModuleJarPlugin>()

        extensions.configure<SocialismusModuleExtension> {
            host.convention("^" + Versions.comparable(Versions.socialismus))
        }

        // The module is the shaded jar; this one holds the project's own classes alone.
        tasks.named<Jar>("jar") { archiveClassifier.set("plain") }
        tasks.named("assemble") { dependsOn("shadowJar") }
    }
}
