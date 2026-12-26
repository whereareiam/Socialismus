plugins {
    id("packaging-module-jar")
}

// A module for the chat journeys: it keeps a message back for a moment before it goes out.
socialismusModule {
    name.set("JourneySlow")
}
