// The Gradle plugins modules are built with, Socialismus's own ones included: a build of its own, because a build cannot
// apply a plugin one of its projects makes. build-logic builds on its classes, and the root build tests and publishes it.
plugins {
    `kotlin-dsl`
    alias(libs.plugins.toolkit.versioning)
    alias(libs.plugins.toolkit.publish.maven)
}

group = "me.whereareiam.socialismus.module"
version = toolkitVersioning.resolvedVersion().get()

java {
    withSourcesJar()
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

kotlin {
    jvmToolchain(21)
}

gradlePlugin {
    plugins {
        create("module") {
            id = "me.whereareiam.socialismus.module"
            implementationClass = "me.whereareiam.socialismus.module.gradle.SocialismusModulePlugin"
            displayName = "Socialismus module"
            description = "Builds the jar of a Socialismus module."
        }
        create("modulePart") {
            id = "me.whereareiam.socialismus.module-part"
            implementationClass = "me.whereareiam.socialismus.module.gradle.ModulePartPlugin"
            displayName = "Part of a Socialismus module"
            description = "Compiles a project whose classes a Socialismus module's jar brings."
        }
    }
}

// The jvmdowngrader classes a test build's jar is given, in a repository of its own, so the tests download nothing.
val testLibraries = configurations.create("testLibraries") {
    isCanBeConsumed = false
    isTransitive = false
}

dependencies {
    // Both are on the class path of who builds a module: it configures Shadow's task and Attache's extension.
    api(libs.shadow)
    api(libs.attache.gradle.plugin)
    implementation(libs.jvmdowngrader)

    testImplementation(gradleTestKit())
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform)
    testLibraries(libs.jvmdowngrader.java.api)
}

// What the plugins name to a build that applies them: the Socialismus they belong to, and what they download.
tasks.processResources {
    val values = mapOf(
        "version" to project.version.toString(),
        "jvmdowngrader" to libs.versions.jvmdowngrader.get()
    )
    inputs.properties(values)
    filesMatching("**/versions.properties") { expand(values) }
}

tasks.test {
    useJUnitPlatform()

    val libraries: FileCollection = testLibraries
    inputs.files(libraries).withPropertyName("testLibraries").withNormalizer(ClasspathNormalizer::class.java)
    jvmArgumentProviders.add { listOf("-Dsocialismus.test.jvmdowngraderApi=${libraries.singleFile.absolutePath}") }
}

// java-gradle-plugin makes the publication, with a marker for each plugin id.
toolkitPublish {
    name.set("pluginMaven")
    includeComponent.set(false)

    pom {
        name.set("Socialismus Module Gradle Plugin")
        description.set("Gradle plugins that build Socialismus modules")
    }
}
