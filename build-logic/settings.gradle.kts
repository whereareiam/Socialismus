rootProject.name = "build-logic"

dependencyResolutionManagement {
    repositories {
        // Asked nowhere else, as in the build's own settings.gradle.kts
        exclusiveContent {
            forRepository { maven("https://registry.whereareiam.me/maven/packages") }
            filter {
                includeGroupAndSubgroups("me.whereareiam")
                includeModule("me.lucko", "jar-relocator")
            }
        }
        gradlePluginPortal()
        mavenCentral()
    }

    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}
