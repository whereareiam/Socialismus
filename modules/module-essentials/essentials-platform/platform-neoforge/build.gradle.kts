plugins {
    id("module-java")
    id("net.neoforged.moddev")
}

// Compiled for the oldest NeoForge Socialismus runs on; what it calls is the same in every later one.
neoForge {
    version = versionCatalogs.named("libs").findVersion("neoforge-1-21-1").get().requiredVersion
}

dependencies {
    compileOnly(projects.moduleEssentialsApi)
}
