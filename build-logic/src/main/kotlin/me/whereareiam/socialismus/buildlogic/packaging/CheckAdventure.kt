package me.whereareiam.socialismus.buildlogic.packaging

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault
import java.util.zip.ZipFile

/**
 * Fails when a jar asks Attache for another major version of Adventure than the one its adventure-platform is built for.
 * adventure-platform fails on another one only when it sends something, and hides why: the BUKKIT jar kicked every player
 * it showed an action bar. NeoForge loads the highest version of a library, so there it would replace it for every mod.
 */
@DisableCachingByDefault(because = "Reading the jar is as quick as a cache")
abstract class CheckAdventure : DefaultTask() {
	@get:InputFile
	@get:PathSensitive(PathSensitivity.NONE)
	abstract val jar: RegularFileProperty

	/** The major version of Adventure the jar's adventure-platform is built for. */
	@get:Input
	abstract val major: Property<Int>

	init {
		group = "verification"
		description = "Checks that the jar downloads only the Adventure its adventure-platform is built for."
	}

	@TaskAction
	fun check() {
		val descriptors = ZipFile(jar.get().asFile).use { zip ->
			zip.entries().asSequence()
				.filter { it.name.startsWith("META-INF/attache/") && it.name.endsWith("/attache.xml") }
				.map { zip.getInputStream(it).reader().readText() }
				.toList()
		}
		val asked = ADVENTURE.findAll(descriptors.joinToString("\n")).map { it.groupValues[1].toInt() }.toSortedSet()

		if (asked != setOf(major.get()))
			throw GradleException("The jar asks for Adventure ${asked.joinToString(" and ")}, its adventure-platform for ${major.get()}")
	}

	private companion object {
		val ADVENTURE = Regex("""artifact-id="adventure-(?:api|key|nbt|text-[a-z0-9-]+)" version="(\d+)""")
	}
}
