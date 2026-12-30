plugins {
    id("net.neoforged.moddev") version "2.0.151"
}

group = "me.whereareiam.socialismus"
version = "0.1.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

neoForge {
    version = "21.1.256"
    runs {
        create("client") {
            client()
        }
    }
}
