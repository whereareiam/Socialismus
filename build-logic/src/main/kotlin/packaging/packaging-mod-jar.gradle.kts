import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import me.whereareiam.socialismus.buildlogic.packaging.CheckAdventure
import me.whereareiam.socialismus.buildlogic.packaging.CheckModJar
import me.whereareiam.socialismus.buildlogic.packaging.Relocations
import org.gradle.jvm.tasks.Jar

// The NEOFORGE jar of one Minecraft version, in a folder of socialismus-platform/type/platform-mod/neoforge/ named
// after that version. Its build file calls socialismusMod(...) with what sets the version apart (SocialismusMod.kt).
//
// NeoForge's mods share one copy of each library, so the jar holds Socialismus's own classes and no library: every
// project declares those it uses to Attache, under their own names, and Attache's locator, which the server installs as
// a mod (attache-neoforge), hands them to NeoForge. Two come in the jar and are relocated as on every platform: Attache
// itself, which loads the modules' libraries, because the locator holds a copy under Attache's own name; and Statistica
// with FastStats, which other mods bring under its own name inside their jars.
plugins {
    id("module-java")
    id("com.gradleup.shadow")
    id("me.whereareiam.attache")
    // The sources in src/ beside the version folders, and what each version changed in them
    id("me.whereareiam.toolkit.version-sources")
}

// ModDevGradle, on the build's class path through its settings plugin (settings.gradle.kts)
apply(plugin = "net.neoforged.moddev")

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val minecraft = projectDir.name
val shippedLibraries = listOf("attache-api", "attache-common", "attache-launcher", "attache-standalone", "chassis-adapter-attache")

dependencies {
    add("implementation", project(":socialismus-api"))
    add("implementation", project(":socialismus-common"))
    add("implementation", project(":socialismus-platform:common"))
    add("implementation", project(":socialismus-module:module"))
    add("implementation", project(":socialismus-adapter-command"))
    add("implementation", project(":integration-packetevents"))
    add("implementation", project(":integration-statistics"))
    add("implementation", libs.findLibrary("attache-standalone").get())
    (add("implementation", libs.findLibrary("statistica-platform-neoforge").get().get()) as ExternalModuleDependency)
        .capabilities { requireCapability("me.whereareiam:statistica-platform-neoforge-faststats") }
    add("compileOnly", libs.findBundle("cloud").get())

    add("attache", libs.findLibrary("guice").get())
    add("attache", libs.findLibrary("chassis-common").get())
    add("attache", libs.findLibrary("chassis-platform-neoforge").get())
    add("attache", libs.findLibrary("conditia-adapter-chassis").get())
}

// What the jar is put together from. The runtime class path, which Shadow would take, also holds the game.
val shipped = configurations.create("shipped") {
    isCanBeConsumed = false
    extendsFrom(configurations.getByName("implementation"))
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
        attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
        attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
    }
}

tasks.named<ShadowJar>("shadowJar") {
    configurations = listOf(shipped)
    archiveBaseName.set(rootProject.name)
    archiveClassifier.set("NEOFORGE-$minecraft")
    destinationDirectory.set(rootProject.layout.buildDirectory.dir("libs"))

    // Socialismus's own projects carry its version; of the libraries only Attache's and those of the statistics are shipped.
    val version = project.version.toString()
    dependencies {
        include {
            it.moduleVersion == version || it.moduleName in shippedLibraries || it.moduleName.startsWith("statistica-")
                    || it.moduleGroup == "dev.faststats.metrics"
        }
    }
    mergeServiceFiles()
    Relocations.entries.forEach { relocate(it.pattern, it.relocatedPattern) }
    relocate("me.whereareiam.chassis.adapter.attache", "me.whereareiam.socialismus.library.chassis.attache")
    exclude("META-INF/maven/**", "META-INF/versions/*/module-info.class", "module-info.class")

    manifest {
        attributes("Plugin-Type" to "NEOFORGE")
    }
}

tasks.named<Jar>("jar") {
    archiveClassifier.set("plain")
}

tasks.named("assemble") {
    dependsOn("shadowJar")
}

val checkModJar = tasks.register<CheckModJar>("checkModJar") {
    jar.set(tasks.named<ShadowJar>("shadowJar").flatMap { it.archiveFile })
}

val checkAdventure = tasks.register<CheckAdventure>("checkAdventure") {
    jar.set(tasks.named<ShadowJar>("shadowJar").flatMap { it.archiveFile })
}

tasks.named("check") {
    dependsOn(checkModJar, checkAdventure)
}
