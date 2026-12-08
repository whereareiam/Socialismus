package me.whereareiam.socialismus.buildlogic.packaging

import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import javax.inject.Inject

/**
 * The plugin jar a server loads, which starts Socialismus's nested classes through the platform's Attache launcher.
 */
abstract class LaunchedJarExtension @Inject constructor(
        objects: ObjectFactory
) {
    /**
     * The class that starts Socialismus, implementing the entry contract of the platform's Attache launcher, which the
     * nested jar names it as a service of.
     */
    val entry: Property<String> = objects.property(String::class.java)
}
