plugins {
    id("packaging-module-jar")
}

socialismusModule {
    name.set("Chatter")
    // Its API reaches the modules that depend on Chatter, such as one that adds a source of answers.
    exports.add("me.whereareiam.socialismus.module.chatter.api")
}

dependencies {
    implementation(projects.moduleChatterApi)
    implementation(projects.moduleChatterCommand)
    implementation(projects.moduleChatterCommon)
    implementation(projects.moduleChatterNetwork)
}
