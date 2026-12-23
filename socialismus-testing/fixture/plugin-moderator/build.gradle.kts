plugins {
    java
}

// A Bukkit plugin for the chat journeys: it edits, cancels and limits messages in the server's own chat event, as
// moderation plugins do, and knows nothing of Socialismus.
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

// Loads on Minecraft 1.16.5 too, which runs on Java 11.
tasks.compileJava {
    options.release.set(11)
}

dependencies {
    compileOnly(libs.journey.bukkit)
}
