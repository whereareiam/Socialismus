package me.whereareiam.socialismus.buildlogic.packaging

/**
 * The launcher of Attache that starts Socialismus's nested classes on a platform: the Attache module that carries it,
 * its class, under the name Socialismus relocates Attache to, as a descriptor names it as the main class, and the
 * contract the nested jar names its entry as a service of. Only Bukkit has one: its servers span Javas from 11 on,
 * while Paper and Velocity jars are built for their oldest Java.
 */
enum class PlatformLauncher(val attache: String, private val launcherClass: String, val entryContract: String) {
    BUKKIT(
        "attache-bukkit",
        "me.whereareiam.attache.platform.bukkit.nested.NestedBukkitPlugin",
        "me.whereareiam.attache.platform.bukkit.nested.BukkitEntry"
    );

    /** The launcher's class in the jar a server loads, where Attache is relocated. */
    val mainClass: String = Relocations.ATTACHE.relocate(launcherClass)

    companion object {
        fun of(platform: String): PlatformLauncher = entries.firstOrNull { it.name == platform }
            ?: error("No Attache launcher starts the platform $platform")
    }
}
