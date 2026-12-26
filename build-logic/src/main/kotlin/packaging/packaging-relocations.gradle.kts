import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import me.whereareiam.socialismus.buildlogic.packaging.Relocations

plugins {
    id("com.gradleup.shadow")
}

// Socialismus provides Configura, and what Configura brings, at runtime. A dependency that brings it too, such as
// Chassis, must not ship a second copy of its classes in the jar.
configurations.named("runtimeClasspath") {
    exclude(group = "me.whereareiam", module = "configura")
}

tasks.withType<ShadowJar>().configureEach {
    // A service file is named after its contract, so it follows the contract's relocation, such as Attache's.
    mergeServiceFiles()
    Relocations.entries.forEach { relocate(it.pattern, it.relocatedPattern) }
    relocate("org.bstats", "me.whereareiam.socialismus.library.bStats")
    // The descriptor of a library's Java module names packages the jar relocated.
    exclude("module-info.class", "META-INF/versions/*/module-info.class")
    relocate("com.fasterxml.jackson", "me.whereareiam.socialismus.library.jackson")
    relocate("com.google.common", "me.whereareiam.socialismus.library.guava")
    relocate("com.google.inject", "me.whereareiam.socialismus.library.guice")

    dependencies {
        exclude(dependency("com.google.inject:guice:.*"))
        exclude(dependency("org.jetbrains:annotations:.*"))
        exclude(dependency("me.whereareiam:configura:.*"))
        exclude(dependency("me.whereareiam.configura.feature:extension:.*"))
        exclude(dependency("me.whereareiam.configura.feature:extension-api:.*"))
        exclude(dependency("me.whereareiam.configura.feature:postprocess:.*"))
        exclude(dependency("me.whereareiam.configura.feature:postprocess-api:.*"))
        exclude(dependency("me.whereareiam.configura.feature:polymorphic:.*"))
        exclude(dependency("me.whereareiam.configura.feature:polymorphic-api:.*"))
        exclude(dependency("me.whereareiam:commandant.*:.*"))
        exclude(dependency("me.whereareiam.conditia:conditia-(api|common|adapter-configura):.*"))
        exclude(dependency("me.whereareiam:keystone-.*:.*"))
        exclude(dependency("me.whereareiam.semantica:.*:.*"))
        exclude(dependency("net.kyori:adventure-api:.*"))
        exclude(dependency("net.kyori:adventure-text-minimessage:.*"))
        exclude(dependency("net.kyori:adventure-text-serializer-legacy:.*"))
        exclude(dependency("net.kyori:adventure-text-serializer-plain:.*"))
        exclude(dependency("net.kyori:adventure-text-serializer-gson:.*"))
    }
}
