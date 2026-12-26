plugins {
    id("packaging-module-jar")
}

socialismusModule {
    name.set("Colorizer")
}

dependencies {
    implementation(projects.moduleColorizerApi)
    implementation(projects.moduleColorizerCommand)
    implementation(projects.moduleColorizerCommon)
}
