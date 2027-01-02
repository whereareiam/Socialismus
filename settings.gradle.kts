rootProject.name = "Socialismus"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    includeBuild("socialismus-module/module-gradle")

    // Toolkit's and Anvil's plugins come only from the registry; the Gradle Plugin Portal, which passes every plugin it
    // lacks on to Maven Central, serves the others.
    repositories {
        exclusiveContent {
            forRepository { maven("https://registry.whereareiam.me/maven/packages") }
            filter { includeGroupAndSubgroups("me.whereareiam") }
        }
        gradlePluginPortal()
    }
}

// The repositories of Minecraft and NeoForge, which the NeoForge jars compile against. Its version is ModDevGradle's
// (moddev in gradle/libs.versions.toml), which build-logic configures.
plugins {
    id("net.neoforged.moddev.repositories") version "2.0.152"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)

    // Gradle asks the repositories in order and gives up when one of them fails, as Maven Central does for GitHub's
    // machines with "429 Too Many Requests". So what only the registry has is asked nowhere else.
    repositories {
        exclusiveContent {
            forRepository { maven("https://registry.whereareiam.me/maven/packages") }
            filter {
                includeGroupAndSubgroups("me.whereareiam")
                includeModule("me.lucko", "jar-relocator")
                // Keystone's builds of adventure-platform-mod, which have a fourth number, such as 6.0.1.1
                includeVersionByRegex("net\\.kyori", "adventure-platform-.*", "\\d+(\\.\\d+){3}")
            }
        }
        exclusiveContent {
            forRepository { maven("https://repo.faststats.dev/releases") }
            filter { includeGroup("dev.faststats.metrics") }
        }
        mavenCentral()

        maven("https://s01.oss.sonatype.org/content/repositories/snapshots/")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://repo.william278.net/releases/")
        maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
        maven("https://repo.codemc.io/repository/maven-releases/")
        maven("https://repo.opencollab.dev/main/")
        maven("https://repo.opencollab.dev/maven-snapshots/")

        // Plugin jars as their authors publish them, such as PacketEvents for the Bubbler journeys.
        exclusiveContent {
            forRepository { maven("https://api.modrinth.com/maven") }
            filter { includeGroup("maven.modrinth") }
        }
    }
}

include(":socialismus-api")
project(":socialismus-api").projectDir = file("socialismus-api")

include(":socialismus-testing")
project(":socialismus-testing").projectDir = file("socialismus-testing")
include(":fixture-module-library")
project(":fixture-module-library").projectDir = file("socialismus-testing/fixture/module-library")
include(":fixture-module-consumer")
project(":fixture-module-consumer").projectDir = file("socialismus-testing/fixture/module-consumer")
include(":fixture-module-faulty")
project(":fixture-module-faulty").projectDir = file("socialismus-testing/fixture/module-faulty")
include(":fixture-module-slow")
project(":fixture-module-slow").projectDir = file("socialismus-testing/fixture/module-slow")
include(":fixture-module-titler")
project(":fixture-module-titler").projectDir = file("socialismus-testing/fixture/module-titler")
include(":fixture-module-withholder")
project(":fixture-module-withholder").projectDir = file("socialismus-testing/fixture/module-withholder")
include(":fixture-module-messenger")
project(":fixture-module-messenger").projectDir = file("socialismus-testing/fixture/module-messenger")
include(":fixture-plugin-moderator")
project(":fixture-plugin-moderator").projectDir = file("socialismus-testing/fixture/plugin-moderator")

include(":socialismus-common")
project(":socialismus-common").projectDir = file("socialismus-common")

include(":socialismus-integration")
project(":socialismus-integration").projectDir = file("socialismus-integration")

include(":socialismus-platform")
project(":socialismus-platform").projectDir = file("socialismus-platform")

include(":socialismus-platform:bundle")
project(":socialismus-platform:bundle").projectDir = file("socialismus-platform/bundle")

include(":socialismus-platform:common")
project(":socialismus-platform:common").projectDir = file("socialismus-platform/common")

include(":socialismus-platform:relocated")
project(":socialismus-platform:relocated").projectDir = file("socialismus-platform/relocated")

include(":platform-bukkit")
project(":platform-bukkit").projectDir = file("socialismus-platform/type/platform-bukkit")

include(":platform-proxy")
project(":platform-proxy").projectDir = file("socialismus-platform/type/platform-proxy")

include(":socialismus-adapter-command")
project(":socialismus-adapter-command").projectDir = file("socialismus-adapter-command")

include(":socialismus-module")
project(":socialismus-module").projectDir = file("socialismus-module")

include(":socialismus-module:module-api")
project(":socialismus-module:module-api").projectDir = file("socialismus-module/module-api")

include(":socialismus-module:module")
project(":socialismus-module:module").projectDir = file("socialismus-module/module")

include(":socialismus-module:module-common")
project(":socialismus-module:module-common").projectDir = file("socialismus-module/module-common")

include(":modules")
project(":modules").projectDir = file("modules")

include(":module-chirper-api")
project(":module-chirper-api").projectDir = file("modules/module-chirper/chirper-api")

include(":module-chirper-common")
project(":module-chirper-common").projectDir = file("modules/module-chirper/chirper-common")

include(":module-chirper-command")
project(":module-chirper-command").projectDir = file("modules/module-chirper/chirper-command")

include(":module-chirper")
project(":module-chirper").projectDir = file("modules/module-chirper/chirper")

include(":module-bubbler-api")
project(":module-bubbler-api").projectDir = file("modules/module-bubbler/bubbler-api")

include(":module-bubbler-common")
project(":module-bubbler-common").projectDir = file("modules/module-bubbler/bubbler-common")

include(":module-bubbler-command")
project(":module-bubbler-command").projectDir = file("modules/module-bubbler/bubbler-command")

include(":module-bubbler")
project(":module-bubbler").projectDir = file("modules/module-bubbler/bubbler")

include(":module-essentials-api")
project(":module-essentials-api").projectDir = file("modules/module-essentials/essentials-api")

include(":module-essentials-common")
project(":module-essentials-common").projectDir = file("modules/module-essentials/essentials-common")

include(":module-essentials-command")
project(":module-essentials-command").projectDir = file("modules/module-essentials/essentials-command")

include(":module-essentials-feature-lock")
project(":module-essentials-feature-lock").projectDir = file("modules/module-essentials/essentials-feature/feature-lock")

include(":module-essentials-feature-restrictions")
project(":module-essentials-feature-restrictions").projectDir = file("modules/module-essentials/essentials-feature/feature-restrictions")

include(":module-essentials-feature-slow-mode")
project(":module-essentials-feature-slow-mode").projectDir = file("modules/module-essentials/essentials-feature/feature-slow-mode")

include(":module-essentials-platform-bukkit")
project(":module-essentials-platform-bukkit").projectDir = file("modules/module-essentials/essentials-platform/platform-bukkit")

include(":module-essentials-platform-neoforge")
project(":module-essentials-platform-neoforge").projectDir = file("modules/module-essentials/essentials-platform/platform-neoforge")

include(":module-essentials")
project(":module-essentials").projectDir = file("modules/module-essentials/essentials")

include(":module-dialogue-api")
project(":module-dialogue-api").projectDir = file("modules/module-dialogue/dialogue-api")

include(":module-dialogue-common")
project(":module-dialogue-common").projectDir = file("modules/module-dialogue/dialogue-common")

include(":module-dialogue-command")
project(":module-dialogue-command").projectDir = file("modules/module-dialogue/dialogue-command")

include(":module-dialogue-network")
project(":module-dialogue-network").projectDir = file("modules/module-dialogue/dialogue-network")

include(":module-dialogue")
project(":module-dialogue").projectDir = file("modules/module-dialogue/dialogue")

include(":module-colorizer-api")
project(":module-colorizer-api").projectDir = file("modules/module-colorizer/colorizer-api")

include(":module-colorizer-common")
project(":module-colorizer-common").projectDir = file("modules/module-colorizer/colorizer-common")

include(":module-colorizer-command")
project(":module-colorizer-command").projectDir = file("modules/module-colorizer/colorizer-command")

include(":module-colorizer")
project(":module-colorizer").projectDir = file("modules/module-colorizer/colorizer")

include(":module-mentionator-api")
project(":module-mentionator-api").projectDir = file("modules/module-mentionator/mentionator-api")

include(":module-mentionator-common")
project(":module-mentionator-common").projectDir = file("modules/module-mentionator/mentionator-common")

include(":module-mentionator-command")
project(":module-mentionator-command").projectDir = file("modules/module-mentionator/mentionator-command")

include(":module-mentionator-network")
project(":module-mentionator-network").projectDir = file("modules/module-mentionator/mentionator-network")

include(":module-mentionator")
project(":module-mentionator").projectDir = file("modules/module-mentionator/mentionator")

include(":module-chatter-api")
project(":module-chatter-api").projectDir = file("modules/module-chatter/chatter-api")

include(":module-chatter-common")
project(":module-chatter-common").projectDir = file("modules/module-chatter/chatter-common")

include(":module-chatter-command")
project(":module-chatter-command").projectDir = file("modules/module-chatter/chatter-command")

include(":module-chatter-network")
project(":module-chatter-network").projectDir = file("modules/module-chatter/chatter-network")

include(":module-chatter")
project(":module-chatter").projectDir = file("modules/module-chatter/chatter")

include(":module-swapper-api")
project(":module-swapper-api").projectDir = file("modules/module-swapper/swapper-api")

include(":module-swapper-common")
project(":module-swapper-common").projectDir = file("modules/module-swapper/swapper-common")

include(":module-swapper-command")
project(":module-swapper-command").projectDir = file("modules/module-swapper/swapper-command")

include(":module-swapper")
project(":module-swapper").projectDir = file("modules/module-swapper/swapper")

include(":module-warden-api")
project(":module-warden-api").projectDir = file("modules/module-warden/warden-api")

include(":module-warden-common")
project(":module-warden-common").projectDir = file("modules/module-warden/warden-common")

include(":module-warden-command")
project(":module-warden-command").projectDir = file("modules/module-warden/warden-command")

include(":module-warden-network")
project(":module-warden-network").projectDir = file("modules/module-warden/warden-network")

include(":module-warden")
project(":module-warden").projectDir = file("modules/module-warden/warden")

include(":module-roomster-api")
project(":module-roomster-api").projectDir = file("modules/module-roomster/roomster-api")

include(":module-roomster-common")
project(":module-roomster-common").projectDir = file("modules/module-roomster/roomster-common")

include(":module-roomster-command")
project(":module-roomster-command").projectDir = file("modules/module-roomster/roomster-command")

include(":module-roomster-network")
project(":module-roomster-network").projectDir = file("modules/module-roomster/roomster-network")

include(":module-roomster")
project(":module-roomster").projectDir = file("modules/module-roomster/roomster")

include(":module-database-api")
project(":module-database-api").projectDir = file("modules/module-database/database-api")

include(":module-database-common")
project(":module-database-common").projectDir = file("modules/module-database/database-common")

include(":module-database")
project(":module-database").projectDir = file("modules/module-database/database")

include(":module-network-api")
project(":module-network-api").projectDir = file("modules/module-network/network-api")

include(":module-network-common")
project(":module-network-common").projectDir = file("modules/module-network/network-common")

include(":module-network")
project(":module-network").projectDir = file("modules/module-network/network")

include(":module-link-common")
project(":module-link-common").projectDir = file("modules/module-link/link-common")

include(":module-link")
project(":module-link").projectDir = file("modules/module-link/link")

include(":module-redis-api")
project(":module-redis-api").projectDir = file("modules/module-redis/redis-api")

include(":module-redis-common")
project(":module-redis-common").projectDir = file("modules/module-redis/redis-common")

include(":module-redis")
project(":module-redis").projectDir = file("modules/module-redis/redis")

include(":module-channelizer-api")
project(":module-channelizer-api").projectDir = file("modules/module-channelizer/channelizer-api")

include(":module-channelizer-common")
project(":module-channelizer-common").projectDir = file("modules/module-channelizer/channelizer-common")

include(":module-channelizer-platform-bukkit")
project(":module-channelizer-platform-bukkit").projectDir = file("modules/module-channelizer/channelizer-platform/platform-bukkit")

include(":module-channelizer")
project(":module-channelizer").projectDir = file("modules/module-channelizer/channelizer")

include(":integration-packetevents")
project(":integration-packetevents").projectDir = file("socialismus-integration/integration-packetevents")

include(":integration-papiproxybridge")
project(":integration-papiproxybridge").projectDir = file("socialismus-integration/integration-papiproxybridge")

include(":integration-placeholderapi")
project(":integration-placeholderapi").projectDir = file("socialismus-integration/integration-placeholderapi")

include(":integration-statistics")
project(":integration-statistics").projectDir = file("socialismus-integration/integration-statistics")

include(":platform-proxy-velocity")
project(":platform-proxy-velocity").projectDir = file("socialismus-platform/type/platform-proxy/velocity")

include(":platform-bukkit-common")
project(":platform-bukkit-common").projectDir = file("socialismus-platform/type/platform-bukkit/common")

include(":platform-bukkit-bukkit")
project(":platform-bukkit-bukkit").projectDir = file("socialismus-platform/type/platform-bukkit/bukkit")

include(":platform-bukkit-paper")
project(":platform-bukkit-paper").projectDir = file("socialismus-platform/type/platform-bukkit/paper")

// The NeoForge mod, one project per Minecraft version it is built for, each a folder named after the version, such as
// :platform-mod-neoforge-1-21-1 in 1.21.1/, beside the sources they share.
file("socialismus-platform/type/platform-mod/neoforge").listFiles { file -> file.resolve("build.gradle.kts").isFile }!!.sorted().forEach { version ->
    val name = "platform-mod-neoforge-" + version.name.replace('.', '-')
    include(":$name")
    project(":$name").projectDir = version
}
