import me.whereareiam.toolkit.versioning.extension.ToolkitVersioningExtension

plugins {
    id("attache-defaults")
    alias(libs.plugins.toolkit.distribution)
    alias(libs.plugins.toolkit.versioning)
}

allprojects {
    version = rootProject.extensions
        .getByType(ToolkitVersioningExtension::class.java)
        .resolvedVersion()
        .get()
}

// The version Chassis compares a module's `host` range with. A pre-release such as -RC7 is written -rc.7, so
// pre-releases order by number; a development build, such as 2.0.0-dev.508+3293b6e, is already a pre-release of the
// release it leads to.
val hostVersion = version.toString().replace(Regex("-RC(\\d+)$"), "-rc.$1")

allprojects {
    extra["socialismusHostVersion"] = hostVersion
}

// The Gradle plugins modules are built with are a build of their own, checked and published with this one.
val moduleGradle = gradle.includedBuild("module-gradle")
listOf("check", "test", "publish", "publishToMavenLocal").forEach { name ->
    tasks.register(name) { dependsOn(moduleGradle.task(":$name")) }
}

defaultTasks("pluginJars")

// The NeoForge mod's projects, one per Minecraft version, each in a folder named after it (settings.gradle.kts).
val neoForgeVersions = subprojects.filter { it.path.startsWith(":platform-mod-neoforge-") }

tasks.register("pluginJars") {
    group = "build"
    description = "Builds the Socialismus jars a server loads, for all supported platforms."

    dependsOn(
        ":socialismus-api:jar",
        ":socialismus-platform:bundle:shadowJar",
        ":platform-proxy-velocity:shadowJar",
        ":platform-bukkit-bukkit:bootstrapJar",
        ":platform-bukkit-paper:shadowJar"
    )
    dependsOn(neoForgeVersions.map { "${it.path}:shadowJar" })
}

// Files a development build or a release ships; assembleDistribution writes them to build/distribution.
toolkitDistribution {
    file("API", ":socialismus-api", "jar")
    // The bundle runs on Paper and Velocity; Modrinth takes each platform's jar on its own.
    file("BUNDLE", ":socialismus-platform:bundle", "shadowJar")
    file("PAPER", ":platform-bukkit-paper", "shadowJar")
    file("BUKKIT", ":platform-bukkit-bukkit", "bootstrapJar")
    file("VELOCITY", ":platform-proxy-velocity", "shadowJar")
    neoForgeVersions.forEach { file("NEOFORGE-${it.projectDir.name}", it.path, "shadowJar") }
    file("Chirper", ":module-chirper", "shadowJar")
    file("Bubbler", ":module-bubbler", "shadowJar")
    file("Dialogue", ":module-dialogue", "shadowJar")
    file("Essentials", ":module-essentials", "shadowJar")
    file("Mentionator", ":module-mentionator", "shadowJar")
    file("Chatter", ":module-chatter", "shadowJar")
    file("Swapper", ":module-swapper", "shadowJar")
    file("Colorizer", ":module-colorizer", "shadowJar")
    file("Warden", ":module-warden", "shadowJar")
    file("Roomster", ":module-roomster", "shadowJar")
    file("Redis", ":module-redis", "shadowJar")
    file("Channelizer", ":module-channelizer", "shadowJar")
    file("Database", ":module-database", "shadowJar")
    file("Network", ":module-network", "shadowJar")
    file("Link", ":module-link", "shadowJar")
}
