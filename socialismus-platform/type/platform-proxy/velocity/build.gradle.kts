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
    // Velocity provides Gson.
    implementation(libs.statistica.platform.velocity) {
        capabilities { requireCapability("me.whereareiam:statistica-platform-velocity-bstats") }
    }
    implementation(libs.statistica.platform.velocity) {
        capabilities { requireCapability("me.whereareiam:statistica-platform-velocity-faststats") }
        exclude(group = "com.google.code.gson")
    }

    compileOnly(libs.keystone.platform.velocity)
    attache(libs.keystone.platform.velocity)
    attache(libs.keystone.integration.papiproxybridge)
    attache(libs.keystone.integration.miniplaceholders)
    attache(libs.cloud.velocity)

    testImplementation(libs.bundles.velocity)
}
