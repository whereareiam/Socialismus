plugins {
    id("packaging-module-jar")
}

socialismusModule {
    name.set("Swapper")
}

dependencies {
    implementation(projects.moduleSwapperApi)
    implementation(projects.moduleSwapperCommand)
    implementation(projects.moduleSwapperCommon)
}
