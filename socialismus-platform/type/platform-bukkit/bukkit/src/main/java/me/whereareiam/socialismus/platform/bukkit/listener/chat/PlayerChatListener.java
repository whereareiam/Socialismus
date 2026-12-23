package me.whereareiam.socialismus.platform.bukkit.listener.chat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.common.chat.ChatCoordinator;
import me.whereareiam.socialismus.common.chat.ChatMessageFactory;
import me.whereareiam.socialismus.listener.DynamicListener;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;
import me.whereareiam.socialismus.service.chat.render.ChatRenderService;
import me.whereareiam.socialismus.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Singleton
@RequiredArgsConstructor(onConstructor_ = {@Inject})
public class PlayerChatListener implements DynamicListener<AsyncPlayerChatEvent> {
	private final ChatCoordinator chatCoordinator;
	private final ChatMessageFactory chatMessageFactory;
	private final ChatRenderService chatRenderService;
	private final ChatOwnershipService chatOwnership;
	private final PlayerRegistry playerRegistry;
	private final ChatDeliveryListener delivery;

	@Override
	public void onEvent(AsyncPlayerChatEvent event) {
		// Another plugin, such as one that mutes players, already refused the message.
		if (event.isCancelled()) return;

		Player player = event.getPlayer();
		// The proxy in front of this server handles the player's chat and shows the message, so this server's copy goes.
		if (!handles(player.getUniqueId())) {
			event.setCancelled(true);
			return;
		}

		Set<Player> recipients = event.getRecipients();
		Component content = Component.text(event.getMessage());

		ChatMessage chatMessage = chatMessageFactory.createChatMessage(
				player.getUniqueId(),
				recipients.stream().map(Entity::getUniqueId).collect(Collectors.toSet()),
				content
		);
		FormattedChatMessage formattedChatMessage = chatCoordinator.coordinate(chatMessage);

		if (formattedChatMessage == null || formattedChatMessage.isCancelled() || !formattedChatMessage.isVanillaSending()) {
			event.setCancelled(true);
			return;
		}

		event.getRecipients().clear();
		event.getRecipients().addAll(
				formattedChatMessage.getRecipients().stream()
						.map(recipient -> player.getServer().getPlayer(recipient.getUniqueId()))
						.filter(Objects::nonNull)
						.collect(Collectors.toSet())
		);

		// The text other plugins see and edit, and the console shows; the players get theirs from ChatDeliveryListener.
		// The server's chat fills its own placeholder of the message into the format.
		Component formatComponent = chatRenderService.renderFormat(formattedChatMessage, formattedChatMessage.getSender(), Component.text("%2$s"));
		event.setFormat(ComponentUtil.toLegacy(formatComponent, true));

		Component renderedMessage = chatRenderService.renderMessage(formattedChatMessage, formattedChatMessage.getSender());
		event.setMessage(ComponentUtil.toLegacy(renderedMessage, true));

		delivery.expect(event, formattedChatMessage);
	}

	private boolean handles(UUID player) {
		return playerRegistry.getPlayerData(player).map(chatOwnership::handles).orElse(true);
	}
}
