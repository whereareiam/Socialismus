plugins {
    id("packaging-module-jar")
}

socialismusModule {
    name.set("Chatter")
}

dependencies {
    implementation(projects.moduleChatterApi)
    implementation(projects.moduleChatterCommand)
    implementation(projects.moduleChatterCommon)
    implementation(projects.moduleChatterNetwork)
}
