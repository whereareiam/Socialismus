package me.whereareiam.socialismus.buildlogic.packaging

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault
import java.util.zip.ZipFile

/**
 * Fails when a NEOFORGE jar carries a library, which would clash with the copy another mod brings, or the game's classes,
 * or lacks the descriptors Attache's locator reads, or asks it for two major versions of Adventure.
 */
@DisableCachingByDefault(because = "Reading the jar is as quick as a cache")
abstract class CheckModJar : DefaultTask() {
	@get:InputFile
	@get:PathSensitive(PathSensitivity.NONE)
	abstract val jar: RegularFileProperty

	init {
		group = "verification"
		description = "Checks that the mod jar holds Socialismus's own classes and its Attache descriptors, and no library."
	}

	@TaskAction
	fun check() {
		val entries = ZipFile(jar.get().asFile).use { zip -> zip.entries().asSequence().map { it.name }.toList() }

		val foreign = entries.filter { it.endsWith(".class") && !it.startsWith("me/whereareiam/socialismus/") }
		if (foreign.isNotEmpty())
			throw GradleException("The mod jar carries classes that are not Socialismus's; declare their library with attache(...): ${foreign.take(5)}")

		val descriptors = entries.filter { it.startsWith("META-INF/attache/") && it.endsWith("/attache.xml") }
		if (descriptors.isEmpty()) throw GradleException("The mod jar carries no Attache descriptor")

		// NeoForge loads the highest version of a library, so one of Adventure 5 would replace Adventure 4 for every mod.
		val text = ZipFile(jar.get().asFile).use { zip -> descriptors.joinToString { zip.getInputStream(zip.getEntry(it)).reader().readText() } }
		val adventure = Regex("""artifact-id="adventure-(?:api|key|text-[a-z0-9-]+)" version="(\d+)""").findAll(text).map { it.groupValues[1] }.toSet()
		if (adventure.size != 1) throw GradleException("The mod jar asks for Adventure ${adventure.sorted().joinToString(" and ")}; one version serves all")
	}
}
