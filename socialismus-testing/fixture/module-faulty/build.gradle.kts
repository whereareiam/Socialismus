plugins {
    id("packaging-module-jar")
}

// A module for the statistics journeys: it stands for a third-party one, and fails.
socialismusModule {
    name.set("JourneyFaulty")
}
