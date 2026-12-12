import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import me.whereareiam.socialismus.buildlogic.packaging.DowngradeExtension
import me.whereareiam.socialismus.buildlogic.packaging.JarDowngrade

// For a jar whose servers run an older Java than Socialismus is built for.
// - A jar with Attache's bootstrap (me.whereareiam.attache.bootstrap): the jar a server loads is downgraded here,
//   since the bootstrap must start on that Java; Socialismus's own jar inside it stays as built and the bootstrap
//   downgrades it together with its libraries, only on a server whose Java is older, so the two always agree on the
//   types of a call between them.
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

var bootstrapped = false
pluginManager.withPlugin("me.whereareiam.attache.bootstrap") {
    bootstrapped = true

    // JvmDowngrader and its ASM already run on the oldest Java, and JvmDowngrader finds its own classes by their names.
    downgrade.untouched.addAll("xyz/wagyourtail/jvmdg/", "me/whereareiam/socialismus/library/asm/")

    // JvmDowngrader's ASM never meets the one some servers ship. It is the one ASM the jar carries, so Socialismus's
    // classes that rewrite classes, such as the Bukkit platform's ModuleAdventureRelocation, compile against it and
    // use it too.
    dependencies {
        add("bootstrap", libs.findLibrary("jvmdowngrader").get())
    }

    listOf("bootstrapJar", "shadowJar").forEach { task ->
        tasks.named<ShadowJar>(task).configure {
            relocate("org.objectweb.asm", "me.whereareiam.socialismus.library.asm")
        }
    }

    downgradeAtBuild("bootstrapJar")
}

afterEvaluate {
    if (!bootstrapped) downgradeAtBuild("shadowJar")
}
