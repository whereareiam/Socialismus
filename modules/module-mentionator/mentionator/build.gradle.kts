plugins {
    id("packaging-module-jar")
}

socialismusModule {
    name.set("Mentionator")
    // Its API reaches the modules that depend on Mentionator, such as one that keeps a tagged player silent.
    exports.add("me.whereareiam.socialismus.module.mentionator.api")
}

dependencies {
    implementation(projects.moduleMentionatorApi)
    implementation(projects.moduleMentionatorCommand)
    implementation(projects.moduleMentionatorCommon)
    implementation(projects.moduleMentionatorNetwork)
}
