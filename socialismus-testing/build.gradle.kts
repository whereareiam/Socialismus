import me.whereareiam.anvil.integration.junit.gradle.AnvilTest
import groovy.json.JsonSlurper
import java.util.zip.ZipFile

plugins {
    java
    alias(libs.plugins.anvil)
    alias(libs.plugins.anvil.junit)
    alias(libs.plugins.anvil.capability.default)
    alias(libs.plugins.anvil.platform.neoforge)
    alias(libs.plugins.anvil.platform.paper)
    alias(libs.plugins.anvil.platform.spigot)
    alias(libs.plugins.anvil.platform.velocity)
}

description = "Live player journeys against packaged Socialismus artifacts"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

dependencies {
    // Socialismus's configuration models, to write a server's files through them.
    anvilImplementation(projects.socialismusApi)
    anvilImplementation(libs.annotations)
    // Stands for Mojang's session server in the journeys whose players have accounts.
    anvilImplementation(libs.anvil.yggdrasil.mock)
    anvilImplementation(libs.conditia.adapter.configura)
    anvilImplementation(libs.conditia.api)
    anvilImplementation(libs.configura)
    // Writes the texts of Socialismus's models, such as a chat's format, as Socialismus reads them.
    anvilImplementation(libs.keystone.common)

    anvilCompileOnly(libs.lombok)

    anvilRuntimeOnly(libs.anvil.protocol.mcprotocol)
    // Anvil runs the journeys' services, such as Redis, on the machine's Docker engine.
    anvilRuntimeOnly(libs.docker.java.core)
    anvilRuntimeOnly(libs.docker.java.transport.zerodep)

    anvilAnnotationProcessor(libs.lombok)

    testImplementation(libs.junit.jupiter)

    testRuntimeOnly(libs.junit.platform)
}

// Anvil's player workers take Adventure only from their protocol library, and the journeys' classpath includes
// what Socialismus's API exposes to compilation, so Adventure stays out of it.
configurations.matching { it.name.startsWith("anvil") }.configureEach {
    exclude(group = "net.kyori")
}

/**
 * The packaged jar of a plugin or module project, built before the journeys that install it.
 */
fun shadedJar(project: ProjectDependency): Configuration = packagedJar(project, "shadowRuntimeElements")

/**
 * The jar a server loads of a plugin project that starts Socialismus through Attache's launcher, such as BUKKIT.
 */
fun bootstrapJar(project: ProjectDependency): Configuration = packagedJar(project, "bootstrapElements")

fun packagedJar(project: ProjectDependency, configuration: String): Configuration =
    configurations.detachedConfiguration(dependencies.project(project.path, configuration))
        .apply { isTransitive = false }

/**
 * The jar of a plugin Socialismus integrates with, as its authors publish it.
 */
fun thirdPartyPlugin(plugin: Provider<MinimalExternalModuleDependency>): Configuration =
    configurations.detachedConfiguration(dependencies.create(plugin.get()))
        .apply { isTransitive = false }

/**
 * Every library the jars of this build download at runtime, laid out as Attache keeps them. The servers of the journeys
 * start with it instead of asking Maven Central, which refuses GitHub's machines with "429 Too Many Requests" once many
 * of them do.
 */
val libraryFolders = configurations.create("libraryFolders") {
    isCanBeConsumed = false
}
rootProject.subprojects {
    val path = path
    pluginManager.withPlugin("me.whereareiam.attache") {
        libraryFolders.dependencies.add(dependencies.project(path, "attacheLibraryFolderElements"))
    }
}
val collectLibraries = tasks.register<Sync>("collectLibraries") {
    from(libraryFolders)
    into(layout.buildDirectory.dir("libraries"))
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

/**
 * Journeys that run at once. Each one has its own network, so the default leaves four processors to every
 * network; a machine with fewer than eight runs one journey after another.
 */
val journeyParallelism = providers.gradleProperty("socialismus.journeys.parallelism").map(String::toInt)
    .orElse((Runtime.getRuntime().availableProcessors() / 4).coerceIn(1, 4))

/**
 * The servers the journeys can run on: the pinned builds of each platform, and the suites with journeys for it. The
 * journeys and the workflows read the same file.
 */
val servers = JsonSlurper().parse(file("src/anvil/resources/servers.json")) as Map<*, *>
val platforms = (servers["platforms"] as Map<*, *>).entries.associate { (name, runs) -> name as String to runs as Map<*, *> }

fun suitesOf(platform: String): List<String> = (platforms.getValue(platform)["suites"] as List<*>).map { it as String }

/**
 * Suites the journeys are split into, each a JUnit tag; socialismus-testing/JOURNEYS.md plans what each one holds.
 */
val journeySuites = platforms.keys.flatMap(::suitesOf).distinct()

/**
 * Chirper's jar with top-level fields of its module.yml replaced, for the journeys that expect Socialismus to refuse
 * it. Each change names a field and its new value in YAML.
 */
fun alteredChirper(artifact: String, vararg changes: Pair<String, String>): TaskProvider<Zip> {
    val chirper = shadedJar(projects.moduleChirper)
    val descriptor = layout.buildDirectory.file("module-fixtures/$artifact/module.yml")
    val alterDescriptor = tasks.register("${artifact}Descriptor") {
        inputs.files(chirper)
        inputs.property("changes", changes.toList().toString())
        outputs.file(descriptor)
        doLast {
            var text = ZipFile(chirper.singleFile).use { jar ->
                jar.getInputStream(jar.getEntry("module.yml")).reader().readText()
            }
            changes.forEach { (field, value) ->
                text = Regex("(?m)^$field:.*(\\n[ \\t-].*)*\\n?").replace(text, "")
                text = text.trimEnd() + "\n$field: $value\n"
            }
            descriptor.get().asFile.writeText(text)
        }
    }

    return tasks.register<Zip>(artifact) {
        from(chirper.elements.map { jars -> jars.map { zipTree(it) } }) {
            exclude("module.yml")
        }
        from(alterDescriptor)
        archiveFileName.set("$artifact.jar")
        destinationDirectory.set(layout.buildDirectory.dir("modules"))
    }
}

val moduleRequiringAnotherVersion = alteredChirper("module-requires-another-version", "host" to "\"^1.0.0\"")

val moduleForAnotherPlatform = alteredChirper("module-for-another-platform", "platforms" to "[{name: velocity}]")

anvil {
    acceptEula()
    engine {
        protocolLibrary("mcprotocol")
        // A server sizes its thread pools from the processors it sees; all of them at once stall the machine.
        processors.set(4)
        // Lets the test processes yield to whatever else the machine is doing. Windows has no nice.
        if (!System.getProperty("os.name").lowercase().contains("win")) processPriority.set("low")
    }

    artifact("libraries", files(collectLibraries))
    artifact("paper", shadedJar(projects.platformBukkitPaper))
    artifact("bukkit", bootstrapJar(projects.platformBukkitBukkit))
    // One jar per Minecraft version; Attache's locator, which a server installs beside it, brings its libraries.
    rootProject.subprojects.filter { it.path.startsWith(":platform-mod-neoforge-") }.forEach { version ->
        artifact("neoforge-${version.projectDir.name}", shadedJar(dependencies.project(version.path)))
    }
    artifact("attache-neoforge", thirdPartyPlugin(libs.attache.neoforge))
    artifact("velocity", shadedJar(projects.platformProxyVelocity))
    artifact("bundle", shadedJar(projects.socialismusPlatform.bundle))
    artifact("chirper", shadedJar(projects.moduleChirper))
    artifact("dialogue", shadedJar(projects.moduleDialogue))
    artifact("mentionator", shadedJar(projects.moduleMentionator))
    artifact("chatter", shadedJar(projects.moduleChatter))
    artifact("swapper", shadedJar(projects.moduleSwapper))
    artifact("colorizer", shadedJar(projects.moduleColorizer))
    artifact("warden", shadedJar(projects.moduleWarden))
    artifact("roomster", shadedJar(projects.moduleRoomster))
    artifact("essentials", shadedJar(projects.moduleEssentials))
    artifact("bubbler", shadedJar(projects.moduleBubbler))
    artifact("redis", shadedJar(projects.moduleRedis))
    artifact("channelizer", shadedJar(projects.moduleChannelizer))
    artifact("database", shadedJar(projects.moduleDatabase))
    artifact("network", shadedJar(projects.moduleNetwork))
    artifact("link", shadedJar(projects.moduleLink))
    artifact("module-requires-another-version", files(moduleRequiringAnotherVersion))
    artifact("module-for-another-platform", files(moduleForAnotherPlatform))
    artifact("module-journey-library", shadedJar(projects.fixtureModuleLibrary))
    artifact("module-journey-consumer", shadedJar(projects.fixtureModuleConsumer))
    artifact("module-journey-faulty", shadedJar(projects.fixtureModuleFaulty))
    artifact("module-journey-slow", shadedJar(projects.fixtureModuleSlow))
    artifact("module-journey-titler", shadedJar(projects.fixtureModuleTitler))
    artifact("module-journey-withholder", shadedJar(projects.fixtureModuleWithholder))
    artifact("module-journey-messenger", shadedJar(projects.fixtureModuleMessenger))
    artifact("plugin-journey-moderator", packagedJar(projects.fixturePluginModerator, "runtimeElements"))
    artifact("packetevents", thirdPartyPlugin(libs.journey.packetevents))
    artifact("placeholderapi", thirdPartyPlugin(libs.journey.placeholderapi))
    // Lets the NeoForge backends of a network take players from Velocity.
    artifact("proxy-compatible-forge", thirdPartyPlugin(libs.journey.proxy.compatible.forge))

    // Each suite runs the journeys of its tag in anvil<Suite>Test, such as anvilChatTest.
    suites {
        journeySuites.forEach { suite ->
            register(suite) {
                includeTags(suite)
            }
        }

        // The journeys whose outcome depends on the Minecraft or Velocity version, whatever their suite; the
        // compatibility workflow runs them at every version of its matrix.
        register("compatibility") {
            includeTags("compatibility")
        }
    }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}

tasks.withType<AnvilTest>().configureEach {
    // Where the journeys run: Paper at the newest versions, unless the run names another platform or version.
    // With part and parts, only the journeys dealt to that part, so several machines share a suite.
    listOf("platform", "minecraft", "velocity", "part", "parts").forEach { name ->
        providers.gradleProperty("socialismus.journeys.$name").orNull?.let { systemProperty("socialismus.journeys.$name", it) }
    }

    // An offline run asked for together with a download starts with what that download got.
    mustRunAfter(tasks.named("anvilDownload"))
    // Fails a journey whose server, player library or container image is missing instead of downloading it, for the
    // workflows.
    if (providers.gradleProperty("socialismus.journeys.offline").map(String::toBoolean).getOrElse(false))
        systemProperty("anvil.offline", "true")

    // A server nobody pinned stops the run; its journeys could all be skipped and look like they passed.
    val platform = providers.gradleProperty("socialismus.journeys.platform").getOrElse("paper")
    val minecraft = providers.gradleProperty("socialismus.journeys.minecraft").getOrElse(servers["minecraft"] as String)
    val builds = platforms[platform]?.get("builds") as Map<*, *>?
        ?: throw InvalidUserDataException("The journeys know no platform $platform, only ${platforms.keys}")
    if (minecraft !in builds)
        throw InvalidUserDataException("The journeys pin no $platform server of Minecraft $minecraft, only ${builds.keys}")

    // A part that does not exist would skip every journey and look like it passed.
    val parts = providers.gradleProperty("socialismus.journeys.parts").map(String::toInt).getOrElse(1)
    val part = providers.gradleProperty("socialismus.journeys.part").map(String::toInt).getOrElse(1)
    if (part !in 1..parts)
        throw InvalidUserDataException("The journeys have no part $part of $parts")

    val suite = name.removePrefix("anvil").removeSuffix("Test").lowercase()
    val missing = suite in journeySuites && suite !in suitesOf(platform)
    onlyIf("the suite has journeys for $platform") {
        if (missing) logger.lifecycle("No journey of the suite $suite runs on $platform.")
        !missing
    }
    systemProperty("junit.jupiter.execution.parallel.enabled", "true")
    systemProperty("junit.jupiter.execution.parallel.mode.default", "concurrent")
    systemProperty("junit.jupiter.execution.parallel.config.strategy", "fixed")
    systemProperty("junit.jupiter.execution.parallel.config.fixed.parallelism", journeyParallelism.get())
    systemProperty("junit.jupiter.execution.parallel.config.fixed.max-pool-size", journeyParallelism.get())
}
