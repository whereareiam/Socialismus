import me.whereareiam.socialismus.buildlogic.packaging.socialismusMod

plugins {
    id("packaging-mod-jar")
}

description = "Socialismus on NeoForge servers of Minecraft 26.2"

socialismusMod(java = 25, adventure = 5, range = "[26.2,26.3)")
