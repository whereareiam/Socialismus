plugins {
    `kotlin-dsl`
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

kotlin {
    jvmToolchain(21)
}

repositories {
    gradlePluginPortal()
    mavenCentral()
    maven("https://registry.whereareiam.me/maven/packages")
}

dependencies {
    implementation(libs.shadow)
    implementation(libs.lombok.plugin)
    implementation(libs.toolkit.publish.maven)
    implementation(libs.toolkit.version.sources)
    implementation(libs.jvmdowngrader)
    implementation(libs.attache.gradle.plugin)
    // packaging-mod-jar configures ModDevGradle; the build applies it through its settings plugin, which puts it on every
    // project's class path (settings.gradle.kts).
    compileOnly(libs.moddev.gradle)
}
