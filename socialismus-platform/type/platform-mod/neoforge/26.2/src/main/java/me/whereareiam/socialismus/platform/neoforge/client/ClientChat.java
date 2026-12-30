package me.whereareiam.socialismus.platform.neoforge.client;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.jetbrains.annotations.NotNull;

/**
 * Client chat calls that changed between Minecraft versions, as Minecraft names them from 26.2 on.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class ClientChat {
	static void add(@NotNull Component message, @NotNull MessageSignature signature) {
		Minecraft.getInstance().gui.hud.getChat().addPlayerMessage(message, signature, GuiMessageTag.system());
	}

	static void delete(@NotNull MessageSignature signature) {
		Minecraft.getInstance().gui.hud.getChat().deleteMessage(signature);
	}
}
