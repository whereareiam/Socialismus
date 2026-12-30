package me.whereareiam.socialismus.platform.neoforge.message;

import me.whereareiam.socialismus.service.chat.MessageRetractor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;

/**
 * Sends {@link RetractChatPayload} to online players whose client supports the optional {@code socialismus:retract_chat}
 * channel. Returns {@code false} if any online player lacks the channel so Socialismus falls back to history replay.
 */
public final class NeoForgeMessageRetractor implements MessageRetractor {
	@Override
	public boolean retract(@NotNull Collection<Integer> messageIds) {
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		if (server == null) return false;

		List<ServerPlayer> players = server.getPlayerList().getPlayers();
		if (players.isEmpty()) return true;

		for (ServerPlayer player : players) {
			if (!player.connection.hasChannel(RetractChatPayload.TYPE)) return false;
		}

		RetractChatPayload payload = new RetractChatPayload(messageIds.stream().mapToInt(Integer::intValue).toArray());
		for (ServerPlayer player : players) {
			PacketDistributor.sendToPlayer(player, payload);
		}
		return true;
	}
}
