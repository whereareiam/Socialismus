import me.whereareiam.socialismus.buildlogic.packaging.socialismusMod

plugins {
    id("packaging-mod-jar")
}

description = "Socialismus on NeoForge servers of Minecraft 26.3"

socialismusMod(java = 25, adventure = 5, range = "[26.3,26.4)")
