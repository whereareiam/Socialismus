import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("packaging-launched-jar")
    id("packaging-downgraded-jar")
}

platform {
    name.set("BUKKIT")
    descriptors.add("plugin.yml")
    // Its shared classes use a relocated Adventure, so they differ from those of Paper and Velocity.
    bundled.set(false)
}

dependencies {
    implementation(projects.platformBukkitCommon)
    implementation(projects.integrationPlaceholderapi)

    compileOnly(libs.bundles.bukkit)
    compileOnly(libs.cloud.paper)
    compileOnly(libs.brigadier)

    attache(libs.adventure)
    attache(libs.adventure.minimessage)
    attache(libs.adventure.plain)
    attache(libs.adventure.gson)
    attache(libs.adventure.platform.bukkit)
    // adventure-platform-bukkit asks for Adventure 4; declaring these keeps its Adventure on the version above.
    attache(libs.adventure.legacy)
    attache(libs.adventure.json.legacy)
    attache(libs.adventure.nbt)
    compileOnly(libs.keystone.platform.bukkit)
    attache(libs.keystone.platform.bukkit)
    attache(libs.keystone.integration.placeholderapi)
    attache(libs.cloud.paper)
    attache(libs.cloud.minecraft.extras)
}

// Relocated, so the Adventure the jar loads never meets the one some servers ship.
val adventureRelocations = mapOf(
    "net.kyori.adventure" to "me.whereareiam.socialismus.library.adventure",
    "net.kyori.option" to "me.whereareiam.socialismus.library.option"
)

launchedJar {
    entry.set("me.whereareiam.socialismus.platform.bukkit.BukkitSocialismus")
}

downgrade {
    // Minecraft 1.16.5, the oldest version the descriptor names, runs on Java 11.
    java.set(11)
}

attache {
    // Every library the jar downloads, also those other projects declare, such as Cloud, Commandant and Keystone.
    adventureRelocations.forEach { (pattern, relocatedPattern) -> relocate(pattern.replace(".", "{}"), relocatedPattern) }
}

tasks.withType<ShadowJar>().configureEach {
    adventureRelocations.forEach { (pattern, relocatedPattern) -> relocate(pattern, relocatedPattern) }
}
