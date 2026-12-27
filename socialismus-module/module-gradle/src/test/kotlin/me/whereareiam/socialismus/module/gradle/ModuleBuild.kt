package me.whereareiam.socialismus.module.gradle

import org.gradle.testkit.runner.GradleRunner
import java.nio.file.Files
import java.nio.file.Path
import java.util.jar.JarOutputStream
import java.util.zip.ZipFile
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText

/**
 * A module's build as somebody outside Socialismus writes it, whose repository holds the module API and JvmDowngrader's
 * classes alone, so nothing is downloaded.
 */
internal class ModuleBuild(private val folder: Path) {
    init {
        val repository = folder.resolve("repository")
        publish(repository, "me.whereareiam.socialismus.module", "api", Versions.socialismus) { target ->
            JarOutputStream(Files.newOutputStream(target)).close()
        }
        publish(repository, "xyz.wagyourtail.jvmdowngrader", "jvmdowngrader-java-api", Versions.jvmdowngrader) { target ->
            Files.copy(Path.of(System.getProperty("socialismus.test.jvmdowngraderApi")), target)
        }

        write("settings.gradle.kts", """
            rootProject.name = "greeter"
            dependencyResolutionManagement { repositories { maven(uri("repository")) } }
        """)
        write("src/main/resources/module.yml", """
            id: greeter
            name: "@projectName@"
            version: "@projectVersion@"
            host: "@host@"
        """)
        write("src/main/java/com/example/greeter/api/Greeting.java", """
            package com.example.greeter.api;

            public record Greeting(String text) {}
        """)
    }

    fun script(module: String) = write("build.gradle.kts", """
        plugins { id("me.whereareiam.socialismus.module") }

        group = "com.example"
        version = "1.2.0-RC3"

        $module
    """)

    fun run(vararg arguments: String): GradleRunner = GradleRunner.create()
        .withProjectDir(folder.toFile())
        .withPluginClasspath()
        .withArguments(*arguments, "--stacktrace")

    fun <T> jar(name: String, read: (ZipFile) -> T): T = ZipFile(folder.resolve("build/libs/$name").toFile()).use(read)

    fun write(path: String, text: String) {
        val file = folder.resolve(path)
        file.parent.createDirectories()
        file.writeText(text.trimIndent() + "\n")
    }

    private fun publish(repository: Path, group: String, artifact: String, version: String, jar: (Path) -> Unit) {
        val target = repository.resolve(group.replace('.', '/')).resolve(artifact).resolve(version).createDirectories()
        target.resolve("$artifact-$version.pom").writeText(
            "<project><modelVersion>4.0.0</modelVersion><groupId>$group</groupId>" +
                    "<artifactId>$artifact</artifactId><version>$version</version></project>"
        )
        jar(target.resolve("$artifact-$version.jar"))
    }
}
