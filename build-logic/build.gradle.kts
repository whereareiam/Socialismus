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

dependencies {
    // How a module's jar is built, which modules built elsewhere share (socialismus-module/module-gradle); it brings
    // Shadow and Attache's plugin.
    implementation("me.whereareiam.socialismus.module:module-gradle")
    implementation(libs.lombok.plugin)
    implementation(libs.toolkit.publish.maven)
    implementation(libs.toolkit.version.sources)
    implementation(libs.asm.commons)
    // packaging-mod-jar configures ModDevGradle; the build applies it through its settings plugin, which puts it on every
    // project's class path (settings.gradle.kts).
    compileOnly(libs.moddev.gradle)
}
