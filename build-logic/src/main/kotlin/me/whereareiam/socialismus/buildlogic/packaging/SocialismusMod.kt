package me.whereareiam.socialismus.buildlogic.packaging

import net.neoforged.moddevgradle.dsl.NeoForgeExtension
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.language.jvm.tasks.ProcessResources

/**
 * Builds Socialismus for the NeoForge of the Minecraft version this project's folder is named after, such as `1.21.1`:
 * the sources every version shares, `src/` beside the version folders, and the folder's own `src/`. NeoForge, Cloud and
 * Keystone come from the version catalog under that version, such as `neoforge-1-21-1`.
 *
 * @param java the Java that Minecraft version runs on
 * @param adventure the major version of the Adventure its adventure-platform-neoforge runs on, 4 or 5
 * @param range the Minecraft versions the jar runs on, as `neoforge.mods.toml` writes them
 */
fun Project.socialismusMod(java: Int, adventure: Int, range: String) {
	val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
	val key = projectDir.name.replace('.', '-')
	val shared = projectDir.parentFile
	val adventureVersion = when (adventure) {
		4 -> libs.version("adventure-neoforge")
		5 -> libs.version("adventure")
		else -> throw GradleException("$path: no Keystone runs on Adventure $adventure")
	}

	extensions.configure<JavaPluginExtension> {
		toolchain.languageVersion.set(JavaLanguageVersion.of(java))
	}

	extensions.getByType<SourceSetContainer>().named("main") {
		this.java.srcDir(shared.resolve("src/main/java"))
		resources.srcDir(shared.resolve("src/main/resources"))
	}

	extensions.configure<NeoForgeExtension> {
		version = libs.version("neoforge-$key")
	}

	dependencies.apply {
		listOf("keystone-platform-neoforge-$key", "cloud-neoforge-$key").forEach { add("attache", libs.library(it)) }
		// The serializers Socialismus uses besides what Keystone brings, at the version it runs on: NeoForge loads the
		// highest one any mod asks for.
		listOf("legacy", "plain", "gson").forEach { add("attache", "net.kyori:adventure-text-serializer-$it:$adventureVersion") }
	}

	// Compiled against the Adventure the jar runs on.
	configurations.configureEach {
		resolutionStrategy.eachDependency {
			if (requested.group == "net.kyori" && requested.name.startsWith("adventure") && !requested.name.startsWith("adventure-platform"))
				useVersion(adventureVersion)
		}
	}

	val modVersion = version.toString()
	tasks.named<ProcessResources>("processResources") {
		inputs.property("modVersion", modVersion)
		inputs.property("range", range)
		filesMatching("META-INF/neoforge.mods.toml") {
			expand(mapOf("version" to modVersion, "range" to range))
		}
	}
}

private fun VersionCatalog.version(alias: String): String =
	findVersion(alias).orElseThrow { GradleException("The version catalog has no version $alias") }.requiredVersion

private fun VersionCatalog.library(alias: String): Any =
	findLibrary(alias).orElseThrow { GradleException("The version catalog has no library $alias") }.get()
