import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import me.whereareiam.attache.plugin.gradle.extension.AttacheExtension
import me.whereareiam.socialismus.buildlogic.packaging.DowngradeExtension
import me.whereareiam.socialismus.buildlogic.packaging.JarDowngrade

// For a jar whose servers run an older Java than Socialismus is built for.
// - A jar Attache's launcher starts (packaging-launched-jar): the jar a server loads is downgraded here, since the
//   launcher must start on that Java; Socialismus's nested classes stay as built and the launcher downgrades them
//   together with their libraries, only on a server whose Java is older, so the two always agree on the types of a
//   call between them.
// - Any other shaded jar, such as a module's: the jar itself is downgraded here.

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val downgrade = extensions.create<DowngradeExtension>("downgrade")

// The stand-ins of newer Java APIs that the downgraded jar calls; JvmDowngrader copies the ones it needs into the jar.
val downgradeJavaApi = configurations.create("downgradeJavaApi") {
    isCanBeConsumed = false
    isTransitive = false
}

dependencies {
    add("downgradeJavaApi", libs.findLibrary("jvmdowngrader-java-api").get())
}

val compileClasspath = configurations.named("compileClasspath")
val shadePrefix = "me/whereareiam/socialismus/library/jvmdg/${project.name.replace('-', '_')}/"

fun downgradeAtBuild(task: String) {
    tasks.named<ShadowJar>(task).configure {
        inputs.property("downgradeJava", downgrade.java)
        inputs.files(downgradeJavaApi).withPropertyName("downgradeJavaApi").withNormalizer(ClasspathNormalizer::class.java)
        doLast(JarDowngrade(
            downgrade.java,
            downgrade.untouched,
            downgradeJavaApi,
            compileClasspath.get(),
            shadePrefix
        ))
    }
}

var launched = false
pluginManager.withPlugin("packaging-launched-jar") {
    launched = true

    // JvmDowngrader and its ASM already run on the oldest Java, and JvmDowngrader finds its own classes by their names.
    downgrade.untouched.addAll("xyz/wagyourtail/jvmdg/", "me/whereareiam/socialismus/library/asm/")

    dependencies {
        add("launcher", libs.findLibrary("attache-downgrade").get())
        add("launcher", libs.findLibrary("jvmdowngrader").get())
    }

    extensions.configure<AttacheExtension>("attache") {
        launch {
            this.downgrade.set(true)
        }
    }

    // JvmDowngrader's ASM never meets the one some servers ship. It is the one ASM the jar carries, so the nested
    // classes that rewrite classes, such as the Bukkit platform's ModuleAdventureRelocation, use it too.
    listOf("pluginJar", "shadowJar").forEach { task ->
        tasks.named<ShadowJar>(task).configure {
            relocate("org.objectweb.asm", "me.whereareiam.socialismus.library.asm")
        }
    }

    downgradeAtBuild("pluginJar")
}

afterEvaluate {
    if (!launched) downgradeAtBuild("shadowJar")
}
