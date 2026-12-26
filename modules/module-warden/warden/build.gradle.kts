plugins {
    id("packaging-module-jar")
}

socialismusModule {
    name.set("Warden")
}

dependencies {
    implementation(projects.moduleWardenApi)
    implementation(projects.moduleWardenCommand)
    implementation(projects.moduleWardenCommon)
    implementation(projects.moduleWardenNetwork)
}
