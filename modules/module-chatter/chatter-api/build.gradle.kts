plugins {
    id("module-api")
}

group = "me.whereareiam.socialismus.module"

toolkitPublish {
    artifactId.set("Chatter")

    pom {
        name.set("Chatter")
        description.set("Public API for Chatter - Socialismus automatic answers module")
    }

    javadoc {
        title.set("Chatter API")
        windowTitle.set("Chatter API")
    }
}
