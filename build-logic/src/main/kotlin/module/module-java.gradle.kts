plugins {
    `java-library`
    id("io.freefair.lombok")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

group = "me.whereareiam"

// Compilation and tests use Java 21 whichever Java runs Gradle.
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

lombok {
    version.set(libs.findVersion("lombok").get().requiredVersion)
}

dependencies {
    add("compileOnly", libs.findLibrary("guice").get())
    add("compileOnly", libs.findLibrary("annotations").get())
    add("compileOnly", libs.findLibrary("conditia-api").get())
    add("compileOnly", libs.findLibrary("configura").get())
    add("compileOnly", libs.findLibrary("configura-feature-extension").get())
    add("compileOnly", libs.findLibrary("configura-feature-postprocess").get())
    add("compileOnly", libs.findLibrary("configura-feature-polymorphic").get())
    add("compileOnly", libs.findLibrary("commandant").get())
    add("compileOnly", libs.findLibrary("keystone-api").get())
    add("compileOnly", libs.findLibrary("semantica-api").get())
    add("annotationProcessor", libs.findLibrary("semantica-processor").get())
    add("compileOnly", libs.findLibrary("strata").get())
    add("compileOnly", libs.findLibrary("strata-adapter-configura").get())
    add("compileOnly", libs.findBundle("adventure").get())
    add("implementation", libs.findLibrary("attache-common").get())

    add("testRuntimeOnly", libs.findLibrary("junit-platform").get())
    add("testImplementation", libs.findBundle("testing").get())
    add("testImplementation", libs.findLibrary("guice").get())
    add("testImplementation", libs.findLibrary("conditia-common").get())
    add("testImplementation", libs.findLibrary("conditia-testing").get())
    add("testImplementation", libs.findLibrary("configura").get())
    add("testImplementation", libs.findLibrary("configura-feature-extension").get())
    add("testImplementation", libs.findLibrary("configura-feature-postprocess").get())
    add("testImplementation", libs.findLibrary("configura-feature-polymorphic").get())
    add("testImplementation", libs.findLibrary("commandant").get())
    add("testImplementation", libs.findLibrary("keystone-api").get())
    add("testImplementation", libs.findLibrary("keystone-common").get())
    add("testImplementation", libs.findLibrary("semantica-common").get())
    add("testImplementation", libs.findLibrary("semantica-syntax-icu").get())
    add("testImplementation", libs.findLibrary("strata").get())
    add("testImplementation", libs.findLibrary("strata-adapter-configura").get())
    add("testImplementation", libs.findBundle("adventure").get())

    if (path != ":socialismus-api") {
        add("compileOnly", project(":socialismus-api"))
        add("testImplementation", project(":socialismus-api"))
    }

    if (path != ":socialismus-api" && path != ":socialismus-common")
        add("testImplementation", testFixtures(project(":socialismus-common")))
}

// Constructors keep their parameters' names, so Configura reads a settings record through its constructor also where
// the BUKKIT jar turned it into a plain class for Java 11.
tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("-parameters")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    ignoreFailures = providers.gradleProperty("ignoreTestFailures")
        .map(String::toBoolean)
        .orElse(false)
        .get()
}

// Tests tagged "integration" start servers in containers, so they run in integrationTest instead of test.
tasks.named<Test>("test") {
    useJUnitPlatform {
        excludeTags("integration")
    }
}

val integrationTest = tasks.register<Test>("integrationTest") {
    description = "Runs the tests that start servers, such as databases, in containers."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    useJUnitPlatform {
        includeTags("integration")
    }
    // Most modules have no such test.
    failOnNoDiscoveredTests = false
    shouldRunAfter(tasks.named("test"))
}

tasks.named("check") {
    dependsOn(integrationTest)
}
