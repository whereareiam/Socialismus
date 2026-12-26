plugins {
    id("module-java")
}

dependencies {
    compileOnly(projects.moduleWardenApi)
    compileOnly(projects.moduleWardenCommon)
    compileOnly(projects.moduleNetworkApi)

    testImplementation(projects.moduleWardenApi)
    testImplementation(projects.moduleWardenCommon)
    testImplementation(projects.moduleNetworkApi)
    testImplementation(projects.moduleNetworkCommon)
    testImplementation(testFixtures(projects.moduleNetworkCommon))
}
