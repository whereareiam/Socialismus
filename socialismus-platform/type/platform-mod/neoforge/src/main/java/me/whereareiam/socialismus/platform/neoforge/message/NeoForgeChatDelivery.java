package me.whereareiam.socialismus.platform.neoforge.message;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.platform.neoforge.actor.NeoForgeSocialismusPlayer;
import me.whereareiam.socialismus.service.chat.ChatMessageDelivery;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.kyori.adventure.text.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

/**
 * Sends chat messages tagged with their history id to clients that registered the optional
 * {@code socialismus:chat_message} channel; returns {@code false} for vanilla clients so they receive normal chat.
 */
public final class NeoForgeChatDelivery implements ChatMessageDelivery {
	@Override
	public boolean send(@NotNull SocialismusPlayer recipient, int messageId, @NotNull Component message) {
		if (!(recipient instanceof NeoForgeSocialismusPlayer neoForge)) return false;

		ServerPlayer player = neoForge.player();
		if (!player.connection.hasChannel(TaggedChatPayload.TYPE)) return false;

		net.minecraft.network.chat.Component nativeMessage = MinecraftServerAudiences.of(neoForge.getSource().getServer()).asNative(message);
		PacketDistributor.sendToPlayer(player, new TaggedChatPayload(messageId, nativeMessage));
		return true;
	}
}
