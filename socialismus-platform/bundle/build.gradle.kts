plugins {
    id("packaging-bundle-jar")
}

// Nothing is downgraded: its Paper side is built for Java 21, which Paper 1.20.6 runs on, and its Velocity side for
// Java 25, which Velocity 4 runs on.
