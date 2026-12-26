plugins {
    id("packaging-module-jar")
}

// A module for the chat journeys: it stands for a moderation module, and keeps messages from being broadcast.
socialismusModule {
    name.set("JourneyWithholder")
}
