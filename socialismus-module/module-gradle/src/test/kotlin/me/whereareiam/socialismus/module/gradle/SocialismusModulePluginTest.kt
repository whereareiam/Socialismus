package me.whereareiam.socialismus.module.gradle

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.DataInputStream
import java.nio.file.Path

class SocialismusModulePluginTest {
    @TempDir
    lateinit var folder: Path

    @Test
    fun theJarIsNamedAfterTheModuleAndItsDescriptorIsFilled() {
        val build = ModuleBuild(folder)
        build.script("""
            socialismusModule {
                name.set("Greeter")
                exports.add("com.example.greeter.api")
            }
        """)

        build.run("assemble").build()

        val descriptor = build.jar("Greeter-1.2.0-RC3.jar") { jar ->
            jar.getInputStream(jar.getEntry("module.yml")).reader().readLines()
        }
        assertEquals(
            listOf(
                "id: greeter",
                "name: \"Greeter\"",
                "version: \"1.2.0-rc.3\"",
                "host: \"^${Versions.comparable(Versions.socialismus)}\"",
                "exports: [com.example.greeter.api]"
            ),
            descriptor
        )
    }

    @Test
    fun theJarRunsOnJava11() {
        val build = ModuleBuild(folder)
        build.script("""socialismusModule { name.set("Greeter") }""")

        build.run("assemble").build()

        val major = build.jar("Greeter-1.2.0-RC3.jar") { jar ->
            DataInputStream(jar.getInputStream(jar.getEntry("com/example/greeter/api/Greeting.class"))).use {
                it.readInt()
                it.readUnsignedShort()
                it.readUnsignedShort()
            }
        }
        assertEquals(55, major)
    }

    @Test
    fun anExportWithoutAClassFailsTheBuild() {
        val build = ModuleBuild(folder)
        build.script("""
            socialismusModule {
                name.set("Greeter")
                exports.add("com.example.greeter.apis")
            }
        """)

        val result = build.run("assemble").buildAndFail()

        assertTrue(result.output.contains("have no class in the module or on its classpath: com.example.greeter.apis"), result.output)
    }

    @Test
    fun theHostRangeCanBeWidened() {
        val build = ModuleBuild(folder)
        build.script("""
            socialismusModule {
                name.set("Greeter")
                host.set(">=2.0.0 <4.0.0")
            }
        """)

        build.run("assemble").build()

        val descriptor = build.jar("Greeter-1.2.0-RC3.jar") { jar ->
            jar.getInputStream(jar.getEntry("module.yml")).reader().readText()
        }
        assertTrue(descriptor.contains("host: \">=2.0.0 <4.0.0\""), descriptor)
    }

    @Test
    fun testsHaveTheLibrariesSocialismusProvides() {
        val build = ModuleBuild(folder)
        build.script("""socialismusModule { name.set("Greeter") }""")

        val tests = build.run("dependencies", "--configuration", "testRuntimeClasspath").build().output
        val module = build.run("dependencies", "--configuration", "runtimeClasspath").build().output

        assertTrue(tests.contains("com.example:provided:1.0"), tests)
        assertFalse(module.contains("com.example:provided"), module)
    }
}
