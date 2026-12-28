plugins {
    id("module-java")
    id("module-texts")
    id("me.whereareiam.attache")
}

dependencies {
    compileOnly(projects.socialismusModule.moduleApi)

    attache(libs.cloud.core)
    attache(libs.cloud.annotations)
    attache(libs.cloud.cooldowns)
    attache(libs.cloud.minecraft.extras)

    testImplementation(libs.cloud.core)
}
