plugins {
    id("module-api")
}

group = "me.whereareiam.socialismus.module"

toolkitPublish {
    artifactId.set("Warden")

    pom {
        name.set("Warden")
        description.set("Public API for Warden - Socialismus automatic moderation module")
    }

    javadoc {
        title.set("Warden API")
        windowTitle.set("Warden API")
    }
}
