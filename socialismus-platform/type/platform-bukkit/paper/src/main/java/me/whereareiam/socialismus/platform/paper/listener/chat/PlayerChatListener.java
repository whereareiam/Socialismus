package me.whereareiam.socialismus.platform.paper.listener.chat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.papermc.paper.event.player.AsyncChatEvent;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.common.chat.ChatCoordinator;
import me.whereareiam.socialismus.common.chat.ChatMessageFactory;
import me.whereareiam.socialismus.listener.DynamicListener;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.platform.paper.renderer.SocialismusRenderer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;
import me.whereareiam.socialismus.service.chat.render.ChatRenderService;
import net.kyori.adventure.audience.Audience;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Singleton
@RequiredArgsConstructor(onConstructor_ = {@Inject})
public class PlayerChatListener implements DynamicListener<AsyncChatEvent> {
	private final ChatCoordinator chatCoordinator;
	private final ChatMessageFactory chatMessageFactory;
	private final ChatRenderService chatRenderService;
	private final PlayerRegistry playerRegistry;
	private final ChatOwnershipService chatOwnership;
	private final ChatDeliveryListener delivery;

	@Override
	public void onEvent(AsyncChatEvent event) {
		// Another plugin, such as one that mutes players, already refused the message.
		if (event.isCancelled()) return;

		Player sender = event.getPlayer();
		// The proxy in front of this server handles the player's chat and shows the message, so this server's copy goes.
		if (!playerRegistry.getPlayerData(sender.getUniqueId()).map(chatOwnership::handles).orElse(true)) {
			event.setCancelled(true);
			return;
		}

		Set<Audience> nonPlayerAudiences = event.viewers().stream()
				.filter(aud -> !(aud instanceof Player))
				.collect(Collectors.toSet());

		Set<UUID> playerRecipientUuids = event.viewers().stream()
				.filter(aud -> aud instanceof Player)
				.map(aud -> ((Player) aud).getUniqueId())
				.collect(Collectors.toSet());

		ChatMessage chatMessage = chatMessageFactory.createChatMessage(
				sender.getUniqueId(),
				playerRecipientUuids,
				event.message()
		);

		FormattedChatMessage formatted = chatCoordinator.coordinate(chatMessage);
		if (formatted == null
				|| formatted.isCancelled()
				|| !formatted.isVanillaSending()) {
			event.setCancelled(true);
			return;
		}

		event.viewers().clear();

		Set<Audience> newPlayerViewers = formatted.getRecipients().stream()
				.map(rec -> sender.getServer().getPlayer(rec.getUniqueId()))
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());
		event.viewers().addAll(newPlayerViewers);

		event.viewers().addAll(nonPlayerAudiences);

		event.renderer(new SocialismusRenderer(formatted, chatRenderService, playerRegistry));
		delivery.expect(event, formatted);
	}
}
