plugins {
    id("packaging-platform-jar")
    id("me.whereareiam.attache")
}

platform {
    name.set("PAPER")
    descriptors.add("paper-plugin.yml")
}

// The Paper API of 26.x is built for Java 25, but Paper runs from 1.21.10 on Java 21: the jar is compiled for Java 21
// against that API, so it runs there as built, with nothing downgraded; Gradle's check of the API's Java is off for that.
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
    disableAutoTargetJvm()
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(21)
}

dependencies {
    implementation(projects.platformBukkitCommon)
    implementation(projects.integrationPlaceholderapi)

    compileOnly(libs.bundles.paper)
    compileOnly(libs.cloud.paper)
    compileOnly(libs.brigadier)
    implementation(libs.attache.paper)

    compileOnly(libs.keystone.platform.paper)
    attache(libs.keystone.platform.paper)
    attache(libs.keystone.integration.placeholderapi)
    attache(libs.keystone.integration.miniplaceholders)
    attache(libs.cloud.paper)
    attache(libs.cloud.minecraft.extras)
}
