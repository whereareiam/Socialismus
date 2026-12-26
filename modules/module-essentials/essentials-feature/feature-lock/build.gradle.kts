plugins {
    id("module-java")
}

dependencies {
    compileOnly(libs.commandant)
    compileOnly(libs.cloud.annotations)
    compileOnly(projects.moduleEssentialsApi)
    compileOnly(projects.moduleEssentialsCommon)

    testImplementation(projects.moduleEssentialsApi)
    testImplementation(projects.moduleEssentialsCommon)
    testImplementation(testFixtures(projects.moduleEssentialsCommon))
}
