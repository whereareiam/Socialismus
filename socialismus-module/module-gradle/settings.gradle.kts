rootProject.name = "module-gradle"

pluginManagement {
    repositories {
        exclusiveContent {
            forRepository { maven("https://registry.whereareiam.me/maven/packages") }
            filter { includeGroupAndSubgroups("me.whereareiam") }
        }
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        // Asked nowhere else, as in Socialismus's own settings.gradle.kts
        exclusiveContent {
            forRepository { maven("https://registry.whereareiam.me/maven/packages") }
            filter { includeGroupAndSubgroups("me.whereareiam") }
        }
        gradlePluginPortal()
        mavenCentral()
    }

    versionCatalogs {
        create("libs") {
            from(files("../../gradle/libs.versions.toml"))
        }
    }
}
