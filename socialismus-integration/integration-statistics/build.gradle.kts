plugins {
    id("module-java")
}

// Statistica comes in every platform's jar, relocated: bStats refuses to run otherwise, and a mod's FastStats would
// clash with the copy another mod brings.
dependencies {
    api(libs.statistica.common)

    compileOnly(projects.socialismusModule.moduleApi)

    testImplementation(projects.socialismusModule.moduleApi)
}
