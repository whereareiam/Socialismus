plugins {
    `java-test-fixtures`
    id("module-java")
    id("module-texts")
    id("me.whereareiam.attache")
}

dependencies {
    compileOnly(projects.socialismusModule.moduleApi)

    implementation(libs.attache.standalone)
    compileOnly(libs.conditia.adapter.configura)
    compileOnly(libs.conditia.common)
    compileOnly(libs.keystone.common)
    compileOnly(libs.keystone.platform.common)
    compileOnly(libs.keystone.integration.conditia)
    compileOnly(libs.semantica.common)
    compileOnly(libs.semantica.format.adventure.common)
    compileOnly(libs.semantica.syntax.icu)
    compileOnly(libs.semantica.source.file)

    testFixturesApi(projects.socialismusApi)
    testFixturesApi(libs.annotations)
    testFixturesApi(libs.bundles.adventure)
    testFixturesApi(libs.keystone.api)
    testFixturesApi(libs.semantica.api)
    testFixturesImplementation(libs.keystone.common)
    testFixturesImplementation(libs.mockito.core)
    testFixturesImplementation(libs.keystone.platform.common)
    testFixturesImplementation(libs.semantica.format.adventure.v5)
    testFixturesImplementation(libs.semantica.common)
    testFixturesImplementation(libs.semantica.syntax.icu)
    testFixturesImplementation(libs.semantica.source.file)
    testFixturesImplementation(libs.configura)
    testFixturesImplementation(libs.commandant)

    attache(libs.configura)
    attache(libs.configura.feature.extension)
    attache(libs.configura.feature.postprocess)
    attache(libs.configura.feature.polymorphic)
    attache(libs.commandant)
    attache(libs.conditia.common)
    attache(libs.conditia.adapter.configura)
    attache(libs.keystone.common)
    attache(libs.keystone.integration.conditia)
    attache(libs.semantica.common)
    attache(libs.semantica.format.adventure.common)
    attache(libs.semantica.syntax.icu)
    attache(libs.semantica.source.file)
    attache(libs.strata)
    attache(libs.strata.adapter.configura)

    testAnnotationProcessor(libs.semantica.processor)

    testImplementation(libs.keystone.platform.common)
    testImplementation(libs.semantica.format.adventure.common)
}
