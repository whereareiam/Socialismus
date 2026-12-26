package me.whereareiam.socialismus.buildlogic.packaging

/**
 * A package Socialismus's jars relocate.
 */
enum class Relocations(val pattern: String, val relocatedPattern: String) {
    ATTACHE("me.whereareiam.attache", "me.whereareiam.socialismus.library.attache"),
    FASTSTATS("dev.faststats", "me.whereareiam.socialismus.library.faststats"),
    STATISTICA("me.whereareiam.statistica", "me.whereareiam.socialismus.library.statistica")
}
