plugins {
    id("module-java")
}

dependencies {
    compileOnly(projects.moduleSwapperApi)

    testImplementation(projects.moduleSwapperApi)
    // Socialismus's own stores and Configura setup, as the module meets them on a server.
    testImplementation(projects.socialismusCommon)
    testImplementation(libs.conditia.adapter.configura)
}
