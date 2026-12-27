import me.whereareiam.socialismus.module.gradle.module.ModuleJarPlugin
import me.whereareiam.socialismus.module.gradle.module.SocialismusModuleExtension

plugins {
    id("packaging-shaded-jar")
}

// What every module's jar is made of, also of one built elsewhere with me.whereareiam.socialismus.module.
apply<ModuleJarPlugin>()

// A module carries the version of the Socialismus it is built with, in the form Chassis compares. It accepts that
// Socialismus and every later one before the next major version.
val moduleVersion = rootProject.extra["socialismusHostVersion"].toString()

extensions.configure<SocialismusModuleExtension> {
    version.set(moduleVersion)
    host.set("^$moduleVersion")
}

dependencies {
    add("compileOnly", project(":socialismus-module:module-api"))
}
