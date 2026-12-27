package me.whereareiam.socialismus.module.gradle

import java.util.Properties

/**
 * The versions this build of the plugins belongs to.
 */
internal object Versions {
    private val properties = Properties().apply {
        Versions::class.java.getResourceAsStream("versions.properties").use(::load)
    }

    /**
     * The Socialismus published together with the plugins, whose API modules compile against.
     */
    val socialismus: String = properties.getProperty("socialismus")

    val jvmdowngrader: String = properties.getProperty("jvmdowngrader")

    /**
     * Writes a version as Chassis compares it: `-RC7` as `-rc.7`, so pre-releases order by number.
     */
    fun comparable(version: String): String = version.replace(Regex("-RC(\\d+)$"), "-rc.$1")
}
