plugins {
    `java-test-fixtures`
    id("module-java")
}

dependencies {
    compileOnly(projects.moduleEssentialsApi)

    // Socialismus around a feature, for the tests of the features.
    testFixturesApi(projects.socialismusApi)
    testFixturesApi(projects.socialismusCommon)
    testFixturesApi(testFixtures(projects.socialismusCommon))
    testFixturesApi(libs.conditia.api)
    testFixturesImplementation(libs.bundles.adventure)
    testFixturesImplementation(libs.conditia.adapter.configura)
    testFixturesImplementation(libs.configura)
    testFixturesImplementation(libs.keystone.api)
    testFixturesImplementation(libs.mockito.core)
    testFixturesImplementation(libs.semantica.api)

    testImplementation(projects.moduleEssentialsApi)
}
