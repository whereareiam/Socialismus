import me.whereareiam.attache.plugin.gradle.extension.AttacheExtension

// What every project's Attache descriptors inherit from the root project, which applies this: libraries with their
// own dependencies, and the repositories Socialismus downloads them from. Applied to the root project, it also puts
// Attache's Gradle plugin on the class path every project applies it from.

plugins {
    id("me.whereareiam.attache")
}

extensions.configure<AttacheExtension>("attache") {
    transitive.set(true)

    mavenLocal()
    repository("https://registry.whereareiam.me/maven/packages")
}
