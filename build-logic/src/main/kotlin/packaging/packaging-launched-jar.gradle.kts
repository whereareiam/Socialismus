import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import me.whereareiam.attache.plugin.gradle.extension.AttacheExtension
import me.whereareiam.socialismus.buildlogic.packaging.LaunchedJarExtension
import me.whereareiam.socialismus.buildlogic.packaging.PlatformExtension
import me.whereareiam.socialismus.buildlogic.packaging.PlatformLauncher

// A plugin jar that starts Socialismus through the platform's Attache launcher, applied after packaging-platform-jar:
// Socialismus's classes stay as built in a nested jar (shadowJar), and the jar a server loads (pluginJar) carries that
// jar beside the descriptors, which name the launcher as their main class, the launcher and Attache.

plugins {
    id("packaging-platform-jar")
    id("me.whereareiam.attache")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val platform = extensions.getByType<PlatformExtension>()
val launchedJar = extensions.create<LaunchedJarExtension>("launchedJar")
val launcher = platform.name.map(PlatformLauncher::of)
val attacheVersion = libs.findVersion("attache").get().requiredVersion

val launcherClasspath = configurations.create("launcher") {
    isCanBeConsumed = false
    dependencies.addLater(launcher.map { dependencyFactory.create("me.whereareiam", it.attache, attacheVersion) })
}
configurations.named("compileOnly") { extendsFrom(launcherClasspath) }

platform.descriptorValues.put("launcher", launcher.map { it.mainClass })

extensions.configure<AttacheExtension>("attache") {
    launch {
        libraries.set(".libraries")
    }
}

// The nested jar names its entry as a service of the launcher's entry contract; the relocation of Attache renames the
// file with the contract (packaging-relocations).
val entryService = tasks.register("entryService") {
    val contract = launcher.map { it.entryContract }
    val entry = launchedJar.entry
    val output = layout.buildDirectory.dir("generated/entry-service")
    inputs.property("contract", contract)
    inputs.property("entry", entry)
    outputs.dir(output)

    doLast {
        val file = output.get().file("META-INF/services/${contract.get()}").asFile
        file.parentFile.mkdirs()
        file.writeText(entry.get() + "\n")
    }
}

tasks.named<ShadowJar>("shadowJar").configure {
    destinationDirectory.set(layout.buildDirectory.dir("nested"))
    from(entryService)
    exclude { element -> platform.descriptors.get().contains(element.path) }

    val launcherModules = provider {
        launcherClasspath.incoming.resolutionResult.allComponents
            .mapNotNull { it.moduleVersion }
            .map { "${it.group}:${it.name}" }
            .toSet()
    }
    dependencies {
        exclude { dependency -> "${dependency.moduleGroup}:${dependency.moduleName}" in launcherModules.get() }
    }
}

val processResources = tasks.named<ProcessResources>("processResources")
val pluginJar = tasks.register<ShadowJar>("pluginJar") {
    group = LifecycleBasePlugin.BUILD_GROUP
    description = "Builds the jar a server loads, which starts Socialismus's nested classes through Attache."
    archiveClassifier.set(platform.name)
    configurations.add(launcherClasspath)

    from(files(processResources).asFileTree.matching {
        include { element -> element.isDirectory || element.path in platform.descriptors.get() }
    })
    from(tasks.named<ShadowJar>("shadowJar").flatMap { it.archiveFile }) {
        into("META-INF/attache")
        rename { "plugin.jar" }
    }

    manifest {
        attributes["Plugin-Type"] = platform.name
    }
}

configurations.create("pluginJarElements") {
    description = "The jar a server loads."
    isCanBeResolved = false
    outgoing.artifact(pluginJar)
}

tasks.named("assemble").configure {
    dependsOn(pluginJar)
}
