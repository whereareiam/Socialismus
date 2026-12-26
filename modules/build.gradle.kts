plugins {
    base
}

tasks.register("moduleArtifacts") {
    group = "build"
    description = "Builds the jars of all official Socialismus modules."

    dependsOn(
        ":module-chirper:build",
        ":module-bubbler:build",
        ":module-dialogue:build",
        ":module-mentionator:build",
        ":module-chatter:build",
        ":module-swapper:build",
        ":module-colorizer:build",
        ":module-warden:build",
        ":module-roomster:build",
        ":module-essentials:build",
        ":module-redis:build",
        ":module-channelizer:build"
    )
}
