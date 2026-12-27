plugins {
    id("packaging-module-jar")
}

socialismusModule {
    name.set("Warden")
    // Its API reaches the modules that depend on Warden, such as one that adds a check.
    exports.add("me.whereareiam.socialismus.module.warden.api")
}

dependencies {
    implementation(projects.moduleWardenApi)
    implementation(projects.moduleWardenCommand)
    implementation(projects.moduleWardenCommon)
    implementation(projects.moduleWardenNetwork)
}
