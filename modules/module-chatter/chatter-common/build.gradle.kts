plugins {
    id("module-java")
}

dependencies {
    compileOnly(projects.moduleChatterApi)

    testImplementation(projects.moduleChatterApi)
    // Socialismus's own stores and Configura setup, as the module meets them on a server.
    testImplementation(projects.socialismusCommon)
    testImplementation(libs.conditia.adapter.configura)
}
