import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import me.whereareiam.socialismus.module.gradle.jar.LibraryRelocationPlugin
import org.gradle.jvm.tasks.Jar

plugins {
    id("module-java")
    id("com.gradleup.shadow")
}

apply<LibraryRelocationPlugin>()

tasks.withType<ShadowJar>().configureEach {
    archiveBaseName.set(rootProject.name)

    val defaultDestination = rootProject.layout.buildDirectory.dir("libs")

    if (providers.gradleProperty("output").isPresent) {
        destinationDirectory.set(file(providers.gradleProperty("output").get()))
    } else {
        destinationDirectory.set(defaultDestination)
    }
}

tasks.named<Jar>("jar").configure {
    dependsOn(tasks.named("shadowJar"))
}
