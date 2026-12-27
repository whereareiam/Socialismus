package me.whereareiam.socialismus.module.gradle

import me.whereareiam.attache.plugin.gradle.extension.AttacheExtension

/**
 * Lists a library with what it depends on, and has it downloaded from where Socialismus's own libraries come from.
 */
fun AttacheExtension.downloadLikeSocialismus() {
    transitive.set(true)
    repository("https://registry.whereareiam.me/maven/packages")
}
