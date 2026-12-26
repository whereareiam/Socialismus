plugins {
    id("module-java")
}

dependencies {
    compileOnly(projects.moduleChatterApi)
    compileOnly(projects.moduleChatterCommon)
    compileOnly(projects.moduleNetworkApi)

    testImplementation(projects.moduleChatterApi)
    testImplementation(projects.moduleChatterCommon)
    testImplementation(projects.moduleNetworkApi)
    testImplementation(projects.moduleNetworkCommon)
    testImplementation(testFixtures(projects.moduleNetworkCommon))
}
