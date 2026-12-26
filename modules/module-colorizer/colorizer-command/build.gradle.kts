plugins {
    id("module-java")
}

dependencies {
    compileOnly(libs.commandant)
    compileOnly(libs.cloud.annotations)
    compileOnly(projects.moduleColorizerApi)

    testImplementation(projects.moduleColorizerApi)
    testImplementation(projects.moduleColorizerCommon)
    testImplementation(testFixtures(projects.moduleColorizerCommon))
    testImplementation(libs.cloud.annotations)
}
