plugins {
    id("module-api")
}

group = "me.whereareiam.socialismus.module"

toolkitPublish {
    artifactId.set("Roomster")

    pom {
        name.set("Roomster")
        description.set("Public API for Roomster - Socialismus chat rooms module")
    }

    javadoc {
        title.set("Roomster API")
        windowTitle.set("Roomster API")
    }
}
