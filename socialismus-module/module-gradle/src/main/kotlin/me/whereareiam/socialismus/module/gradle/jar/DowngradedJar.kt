package me.whereareiam.socialismus.module.gradle.jar

import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import me.whereareiam.socialismus.module.gradle.Versions
import org.gradle.api.Project
import org.gradle.api.tasks.ClasspathNormalizer
import org.gradle.kotlin.dsl.named

private const val JAVA_API = "downgradeJavaApi"

/**
 * Rewrites the jar a task writes for the Java [downgrade] names, once it is written.
 */
fun Project.downgradeJar(task: String, downgrade: DowngradeExtension) {
    // The stand-ins of newer Java APIs that the downgraded jar calls; JvmDowngrader copies the ones it needs into the jar.
    val javaApi = configurations.findByName(JAVA_API) ?: configurations.create(JAVA_API) {
        isCanBeConsumed = false
        isTransitive = false
        dependencies.add(project.dependencies.create("xyz.wagyourtail.jvmdowngrader:jvmdowngrader-java-api:${Versions.jvmdowngrader}"))
    }
    val compileClasspath = configurations.named("compileClasspath")
    val shadePrefix = "me/whereareiam/socialismus/library/jvmdg/${name.replace('-', '_')}/"

    tasks.named<ShadowJar>(task) {
        inputs.property("downgradeJava", downgrade.java)
        inputs.files(javaApi).withPropertyName("downgradeJavaApi").withNormalizer(ClasspathNormalizer::class.java)
        doLast(JarDowngrade(downgrade.java, downgrade.untouched, javaApi, compileClasspath.get(), shadePrefix))
    }
}
