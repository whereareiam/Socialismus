plugins {
    id("module-java")
}

dependencies {
    compileOnly(projects.integrationBstats)
    compileOnly(projects.integrationPacketevents)
    compileOnly(projects.socialismusAdapterCommand)
    compileOnly(projects.socialismusCommon)
    compileOnly(projects.socialismusModule.module)

    compileOnly(libs.bStats)
    // ModuleRelocation's: the BUKKIT jar brings its own, NeoForge's servers have it; other platforms never load it.
    compileOnly(libs.asm.commons)
    compileOnly(libs.chassis.api)
}
