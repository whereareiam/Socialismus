plugins {
    id("module-java")
}

dependencies {
    compileOnly(projects.socialismusModule.moduleApi)
    compileOnly(projects.socialismusPlatform.common)
    implementation(projects.socialismusApi)
    implementation(projects.integrationStatistics)

    compileOnly(libs.semantica.format.adventure.common)
    compileOnly(libs.spigot)
    implementation(libs.chassis.platform.bukkit)
    // The servers provide Gson; the BUKKIT jar, which also runs on old ones, brings its own.
    implementation(libs.statistica.platform.bukkit) {
        capabilities { requireCapability("me.whereareiam:statistica-platform-bukkit-bstats") }
    }
    implementation(libs.statistica.platform.bukkit) {
        capabilities { requireCapability("me.whereareiam:statistica-platform-bukkit-faststats") }
        exclude(group = "com.google.code.gson")
    }

    testImplementation(libs.semantica.format.adventure.common)
    testImplementation(libs.spigot)
}
