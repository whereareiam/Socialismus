package me.whereareiam.socialismus.platform.neoforge.listener.chat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.common.chat.ChatCoordinator;
import me.whereareiam.socialismus.common.chat.ChatMessageFactory;
import me.whereareiam.socialismus.common.chat.broadcast.ChatBroadcaster;
import me.whereareiam.socialismus.listener.DynamicListener;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;
import net.kyori.adventure.text.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.ServerChatEvent;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PlayerChatListener implements DynamicListener<ServerChatEvent> {
	private final ChatCoordinator chatCoordinator;
	private final ChatBroadcaster chatBroadcaster;
	private final ChatMessageFactory chatMessageFactory;
	private final ChatOwnershipService chatOwnership;
	private final PlayerRegistry playerRegistry;

	@Override
	public void onEvent(ServerChatEvent event) {
		// Socialismus shows the message itself: the game sends every player the same text.
		event.setCanceled(true);

		ServerPlayer sender = event.getPlayer();
		// The proxy in front of this server handles the player's chat and shows the message.
		if (!playerRegistry.getPlayerData(sender.getUUID()).map(chatOwnership::handles).orElse(true)) return;

		Set<UUID> recipients = sender.level().getServer().getPlayerList().getPlayers().stream().map(ServerPlayer::getUUID).collect(Collectors.toSet());
		ChatMessage chatMessage = chatMessageFactory.createChatMessage(sender.getUUID(), recipients, Component.text(event.getRawText()));

		FormattedChatMessage formatted = chatCoordinator.coordinate(chatMessage);
		if (formatted != null && !formatted.isCancelled() && formatted.isVanillaSending())
			chatBroadcaster.broadcast(formatted);
	}
}
