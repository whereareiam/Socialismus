plugins {
    id("module-java")
}

dependencies {
    compileOnly(projects.socialismusModule.moduleApi)
    compileOnly(projects.socialismusPlatform.common)
    implementation(projects.socialismusApi)
    implementation(projects.integrationBstats)

    compileOnly(libs.semantica.format.adventure.common)
    compileOnly(libs.spigot)
    implementation(libs.bundles.bStats.bukkit)
    implementation(libs.chassis.platform.bukkit)

    testImplementation(libs.semantica.format.adventure.common)
    testImplementation(libs.spigot)
}
