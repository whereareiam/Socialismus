plugins {
    id("packaging-module-jar")
}

socialismusModule {
    name.set("Roomster")
    // Its API reaches the modules that depend on Roomster, such as one that adds a role.
    exports.add("me.whereareiam.socialismus.module.roomster.api")
}

dependencies {
    implementation(projects.moduleRoomsterApi)
    implementation(projects.moduleRoomsterCommand)
    implementation(projects.moduleRoomsterCommon)
    implementation(projects.moduleRoomsterNetwork)
}
