package me.whereareiam.socialismus.buildlogic.packaging

/**
 * A package Socialismus's jars relocate, named once for the relocation and for the descriptors that name a class in it.
 */
enum class Relocations(val pattern: String, val relocatedPattern: String) {
    ATTACHE("me.whereareiam.attache", "me.whereareiam.socialismus.library.attache");

    /** Returns a class name as the relocated jar has it. */
    fun relocate(className: String): String =
        if (className.startsWith("$pattern.")) relocatedPattern + className.removePrefix(pattern) else className
}
