plugins {
    base
}

tasks.register("integrationModules") {
    group = "build"
    description = "Builds all Socialismus integration modules."

    dependsOn(
        ":integration-packetevents:build",
        ":integration-papiproxybridge:build",
        ":integration-placeholderapi:build",
        ":integration-statistics:build"
    )
}
