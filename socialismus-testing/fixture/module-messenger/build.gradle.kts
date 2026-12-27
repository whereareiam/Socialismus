plugins {
    id("packaging-module-jar")
}

// A module for the Dialogue journeys: it stands for one that brings its own message system, shared with a website.
socialismusModule {
    name.set("JourneyMessenger")
}

dependencies {
    compileOnly(projects.moduleDialogueApi)
}
