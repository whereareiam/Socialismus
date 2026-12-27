import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import me.whereareiam.socialismus.module.gradle.jar.DowngradeExtension
import me.whereareiam.socialismus.module.gradle.jar.downgradeJar

// The BUKKIT jar, whose servers run an older Java than Socialismus is built for. The jar a server loads is downgraded
// here, since Attache's bootstrap in it must start on that Java; Socialismus's own jar inside it stays as built and the
// bootstrap downgrades it together with its libraries, only on a server whose Java is older, so the two always agree on
// the types of a call between them. A module's jar is downgraded by ModuleJarPlugin.

plugins {
    id("me.whereareiam.attache.bootstrap")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val downgrade = extensions.create<DowngradeExtension>("downgrade")

// JvmDowngrader and its ASM already run on the oldest Java, and JvmDowngrader finds its own classes by their names.
downgrade.untouched.addAll("xyz/wagyourtail/jvmdg/", "me/whereareiam/socialismus/library/asm/")

// JvmDowngrader's ASM never meets the one some servers ship. It is the one ASM the jar carries, so Socialismus's
// classes that rewrite classes, such as ModuleRelocation, compile against it and use it too.
dependencies {
    add("bootstrap", libs.findLibrary("jvmdowngrader").get())
}

listOf("bootstrapJar", "shadowJar").forEach { task ->
    tasks.named<ShadowJar>(task).configure {
        relocate("org.objectweb.asm", "me.whereareiam.socialismus.library.asm")
    }
}

downgradeJar("bootstrapJar", downgrade)
