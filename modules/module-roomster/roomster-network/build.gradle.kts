plugins {
    id("module-java")
}

dependencies {
    compileOnly(projects.moduleRoomsterApi)
    compileOnly(projects.moduleRoomsterCommon)
    compileOnly(projects.moduleNetworkApi)

    testImplementation(projects.moduleRoomsterApi)
    testImplementation(projects.moduleRoomsterCommon)
    testImplementation(projects.moduleNetworkApi)
    testImplementation(projects.moduleNetworkCommon)
    testImplementation(testFixtures(projects.moduleNetworkCommon))
}
