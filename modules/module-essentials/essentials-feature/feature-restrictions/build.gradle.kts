plugins {
    id("module-java")
}

dependencies {
    compileOnly(projects.moduleEssentialsApi)
    compileOnly(projects.moduleEssentialsCommon)

    testImplementation(projects.moduleEssentialsApi)
    testImplementation(projects.moduleEssentialsCommon)
    testImplementation(testFixtures(projects.moduleEssentialsCommon))
}
