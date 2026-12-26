plugins {
    id("module-api")
}

group = "me.whereareiam.socialismus.module"

toolkitPublish {
    artifactId.set("Swapper")

    pom {
        name.set("Swapper")
        description.set("Public API for Swapper - Socialismus word swapping module")
    }

    javadoc {
        title.set("Swapper API")
        windowTitle.set("Swapper API")
    }
}
