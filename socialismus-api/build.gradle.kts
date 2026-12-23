plugins {
    id("module-api")
    alias(libs.plugins.buildconfig)
}

group = "me.whereareiam.socialismus"

dependencies {
    compileOnlyApi(libs.guice)
    compileOnlyApi(libs.annotations)
    compileOnlyApi(libs.conditia.api)
    compileOnlyApi(libs.configura)
    compileOnlyApi(libs.configura.feature.extension.api)
    compileOnlyApi(libs.configura.feature.postprocess.api)
    compileOnlyApi(libs.configura.feature.polymorphic.api)
    compileOnlyApi(libs.keystone.api)
    compileOnlyApi(libs.semantica.api)
    compileOnlyApi(libs.strata)
    compileOnlyApi(libs.strata.adapter.configura)
    // Modules are compiled against what this API names, and must run on the Adventure 4 of the BUKKIT jar too.
    compileOnlyApi(libs.bundles.adventure.v4)
}

buildConfig {
    packageName("me.whereareiam.socialismus")

    buildConfigField("String", "NAME", "\"${rootProject.name}\"")
    buildConfigField("String", "VERSION", "\"${rootProject.version}\"")
    // The version modules' `host` ranges are compared with; see the root build.
    buildConfigField("String", "HOST_VERSION", "\"${rootProject.extra["socialismusHostVersion"]}\"")

    val catalog = rootProject.extensions.getByType<VersionCatalogsExtension>().named("libs")
    catalog.versionAliases.forEach { alias ->
        val version = catalog.findVersion(alias).get().toString()
        val fieldName = alias.replace("-", "_").replace(".", "_").uppercase()
        buildConfigField("String", fieldName, "\"$version\"")
    }
}

toolkitPublish {
    artifactId.set("api")

    pom {
        description.set("Public API for Socialismus - Minecraft communication management plugin")
        name.set("Socialismus API")
    }

    javadoc {
        title.set("Socialismus API")
        windowTitle.set("Socialismus API")
    }
}
