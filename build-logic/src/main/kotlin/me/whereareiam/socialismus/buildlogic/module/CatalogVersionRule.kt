package me.whereareiam.socialismus.buildlogic.module

import org.gradle.api.artifacts.CacheableRule
import org.gradle.api.artifacts.ComponentMetadataContext
import org.gradle.api.artifacts.ComponentMetadataRule
import javax.inject.Inject

/**
 * Lets every library ask for one group at the version the catalog names, whichever it was built with. Unlike a
 * configuration's resolution strategy, it also holds where Attache resolves the libraries a jar lists.
 */
@CacheableRule
abstract class CatalogVersionRule @Inject constructor(
    private val group: String,
    private val version: String
) : ComponentMetadataRule {
    override fun execute(context: ComponentMetadataContext) {
        context.details.allVariants {
            withDependencies {
                filter { it.group == group }.forEach { it.version { require(version) } }
            }
        }
    }
}
