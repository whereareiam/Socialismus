import me.whereareiam.attache.plugin.gradle.extension.AttacheExtension

plugins {
    `java-test-fixtures`
    id("module-java")
    id("me.whereareiam.attache")
}

dependencies {
    compileOnly(projects.socialismusModule.moduleApi)

    implementation(libs.attache.standalone)
    compileOnly(libs.conditia.adapter.configura)
    compileOnly(libs.conditia.common)
    compileOnly(libs.keystone.common)
    compileOnly(libs.keystone.integration.conditia)
    compileOnly(libs.semantica.common)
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

    attache(libs.guice)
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
    attache(libs.semantica.syntax.icu)
    attache(libs.semantica.source.file)
    attache(libs.strata)
    attache(libs.strata.adapter.configura)
}

extensions.configure<AttacheExtension>("attache") {
    // Socialismus ships Configura with its Jackson and SnakeYAML relocated, so every library that reaches them, such
    // as Keystone's Configura module and Semantica's file sources, is relocated alike.
    relocate("com{}fasterxml{}jackson", "me.whereareiam.socialismus.library.jackson")
    relocate("org{}yaml{}snakeyaml", "me.whereareiam.socialismus.library.snakeyaml")

    library(libs.guice) {
        relocate("com{}google{}inject", "me.whereareiam.socialismus.library.guice")
        relocate("com{}google{}common", "me.whereareiam.socialismus.library.guava")
    }
}
