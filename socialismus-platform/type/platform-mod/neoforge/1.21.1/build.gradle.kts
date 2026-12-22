import me.whereareiam.socialismus.buildlogic.packaging.socialismusMod

plugins {
    id("packaging-mod-jar")
}

description = "Socialismus on NeoForge servers of Minecraft 1.21.1"

socialismusMod(java = 21, adventure = 4, range = "[1.21.1,1.21.2)")
