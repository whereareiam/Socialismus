plugins {
    `java-test-fixtures`
    id("module-java")
}

dependencies {
    compileOnly(projects.moduleColorizerApi)

    // Colorizer over Socialismus's own stores, conditions and Configura setup, as the module meets them on a server,
    // for the tests of its parts.
    testFixturesApi(projects.moduleColorizerApi)
    testFixturesApi(projects.socialismusApi)
    testFixturesApi(projects.socialismusCommon)
    testFixturesApi(testFixtures(projects.socialismusCommon))
    testFixturesApi(libs.bundles.adventure)
    testFixturesApi(libs.bundles.testing)
    testFixturesApi(libs.conditia.adapter.configura)
    testFixturesApi(libs.conditia.common)
    testFixturesApi(libs.configura)
    testFixturesApi(libs.configura.feature.polymorphic)
    testFixturesApi(libs.configura.feature.postprocess)
    testFixturesCompileOnly(libs.annotations)
}
