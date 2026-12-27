plugins {
    id("packaging-module-jar")
}

socialismusModule {
    name.set("Dialogue")
    // Its API reaches the modules that depend on Dialogue, such as one that brings its own message system.
    exports.add("me.whereareiam.socialismus.module.dialogue.api")
}

dependencies {
    implementation(projects.moduleDialogueApi)
    implementation(projects.moduleDialogueCommand)
    implementation(projects.moduleDialogueCommon)
    implementation(projects.moduleDialogueNetwork)
}
