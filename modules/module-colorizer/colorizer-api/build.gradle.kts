plugins {
    id("module-api")
}

group = "me.whereareiam.socialismus.module"

toolkitPublish {
    artifactId.set("Colorizer")

    pom {
        name.set("Colorizer")
        description.set("Public API for Colorizer - Socialismus message colors module")
    }

    javadoc {
        title.set("Colorizer API")
        windowTitle.set("Colorizer API")
    }
}
