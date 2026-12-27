plugins {
    id("module-java")
    id("me.whereareiam.attache")
}

description = "What the plugin jars' downloaded libraries are relocated to, and the ones only relocated libraries need"

// A plugin jar relocates packages (LibraryRelocationPlugin) so they never meet the copies of another plugin or the
// server, and what it downloads must call them by the same names. This project's Attache descriptor, which every
// plugin jar carries, says so for all of them. NeoForge's mods share one copy of a library instead, so its jars leave
// this project out and bring Guice under its own name (packaging-mod-jar).
dependencies {
    attache(libs.guice)
}

attache {
    // Socialismus ships Configura with its Jackson and SnakeYAML relocated, so every library that reaches them, such
    // as Keystone's Configura module and Semantica's file sources, is relocated alike.
    relocate("com{}fasterxml{}jackson", "me.whereareiam.socialismus.library.jackson")
    relocate("org{}yaml{}snakeyaml", "me.whereareiam.socialismus.library.snakeyaml")

    library(libs.guice) {
        relocate("com{}google{}inject", "me.whereareiam.socialismus.library.guice")
        relocate("com{}google{}common", "me.whereareiam.socialismus.library.guava")
    }
}
