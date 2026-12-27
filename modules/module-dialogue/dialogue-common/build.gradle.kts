plugins {
    id("module-java")
}

dependencies {
    compileOnly(projects.moduleDialogueApi)

    testImplementation(projects.moduleDialogueApi)
    // Socialismus's own stores, resources and Configura setup, as the module meets them on a server.
    testImplementation(projects.socialismusCommon)
    testImplementation(projects.socialismusModule.moduleCommon)
    testImplementation(libs.conditia.adapter.configura)
}
