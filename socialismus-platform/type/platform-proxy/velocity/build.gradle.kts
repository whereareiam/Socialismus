plugins {
    id("packaging-platform-jar")
    id("me.whereareiam.attache")
}

platform {
    name.set("VELOCITY")
    descriptors.add("velocity-plugin.json")
}

// The Velocity API of 4.x is built for Java 25.
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

dependencies {
    compileOnly(projects.socialismusModule.moduleApi)
    implementation(projects.integrationPapiproxybridge)

    compileOnly(libs.bundles.velocity)
    annotationProcessor(libs.velocity)
    implementation(libs.attache.velocity)
    implementation(libs.chassis.platform.velocity)
    implementation(libs.bundles.bStats.velocity)

    compileOnly(libs.keystone.platform.velocity)
    attache(libs.keystone.platform.velocity)
    attache(libs.keystone.integration.papiproxybridge)
    attache(libs.keystone.integration.miniplaceholders)
    attache(libs.cloud.velocity)

    testImplementation(libs.bundles.velocity)
}
