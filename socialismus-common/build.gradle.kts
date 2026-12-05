import me.whereareiam.attache.plugin.gradle.extension.AttacheExtension

plugins {
    id("module-java")
    alias(libs.plugins.attache)
}

dependencies {
    compileOnly(projects.socialismusModule.moduleApi)

    implementation(libs.attache.standalone)
    implementation(libs.conditia.adapter.configura)
    implementation(libs.conditia.common)

    attache(libs.guice)
    attache(libs.configura)
    attache(libs.configura.feature.extension)
    attache(libs.configura.feature.postprocess)
    attache(libs.configura.feature.polymorphic)
    attache(libs.commandant)
    attache(libs.keystone)
    attache(libs.strata)
    attache(libs.strata.api)
    attache(libs.strata.adapter.configura)
}

extensions.configure<AttacheExtension>("attache") {
    // Strata and its Configura adapter both load the Strata API. Declared on its own, it keeps its own settings
    // instead of the adapter's relocations, which only the adapter's classes need.
    library(libs.strata.api)

    library(libs.strata.adapter.configura) {
        // It asks for Configura 2.0.0; Socialismus ships its own, newer Configura.
        excludeTransitive("me.whereareiam", "configura")
        relocate("com{}fasterxml{}jackson", "me.whereareiam.socialismus.library.jackson")
        relocate("org{}yaml{}snakeyaml", "me.whereareiam.socialismus.library.snakeyaml")
    }

    library(libs.guice) {
        relocate("com{}google{}inject", "me.whereareiam.socialismus.library.guice")
        relocate("com{}google{}common", "me.whereareiam.socialismus.library.guava")
    }

    library(libs.configura) {
        relocate("com{}fasterxml{}jackson", "me.whereareiam.socialismus.library.jackson")
        relocate("org{}yaml{}snakeyaml", "me.whereareiam.socialismus.library.snakeyaml")
    }

    library(libs.configura.feature.extension) {
        relocate("com{}fasterxml{}jackson", "me.whereareiam.socialismus.library.jackson")
        relocate("org{}yaml{}snakeyaml", "me.whereareiam.socialismus.library.snakeyaml")
    }

    library(libs.configura.feature.postprocess) {
        relocate("com{}fasterxml{}jackson", "me.whereareiam.socialismus.library.jackson")
        relocate("org{}yaml{}snakeyaml", "me.whereareiam.socialismus.library.snakeyaml")
    }

    library(libs.configura.feature.polymorphic) {
        relocate("com{}fasterxml{}jackson", "me.whereareiam.socialismus.library.jackson")
        relocate("org{}yaml{}snakeyaml", "me.whereareiam.socialismus.library.snakeyaml")
    }
}
