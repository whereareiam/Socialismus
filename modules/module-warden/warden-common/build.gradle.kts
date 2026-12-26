plugins {
    id("module-java")
}

dependencies {
    compileOnly(projects.moduleWardenApi)

    testImplementation(projects.moduleWardenApi)
    // Socialismus's own stores and Configura setup, as the module meets them on a server.
    testImplementation(projects.socialismusCommon)
    testImplementation(libs.conditia.adapter.configura)
}
