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
    implementation(libs.shadow)
    implementation(libs.lombok.plugin)
    implementation(libs.toolkit.publish.maven)
    implementation(libs.toolkit.version.sources)
    implementation(libs.jvmdowngrader)
    implementation(libs.attache.gradle.plugin)
    implementation(libs.asm.commons)
    // packaging-mod-jar configures ModDevGradle; the build applies it through its settings plugin, which puts it on every
    // project's class path (settings.gradle.kts).
    compileOnly(libs.moddev.gradle)
}
