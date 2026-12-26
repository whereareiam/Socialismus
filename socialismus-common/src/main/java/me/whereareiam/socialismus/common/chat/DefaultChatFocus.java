package me.whereareiam.socialismus.common.chat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.base.EventOrder;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.chat.ChatReceivedEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerRemovedEvent;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.chat.focus.ChatFocus;
import me.whereareiam.socialismus.service.chat.focus.FocusTarget;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps the targets of the players on this server and hands them what these write in chat.
 */
@Singleton
public class DefaultChatFocus implements ChatFocus, EventListener {
	private final Map<UUID, FocusTarget> targets = new ConcurrentHashMap<>();
	private final PlayerRegistry players;

	@Inject
	public DefaultChatFocus(@NotNull PlayerRegistry players, @NotNull EventManager eventManager) {
		this.players = players;
		eventManager.register(this);
	}

	@Override
	public void enter(@NotNull SocialismusPlayer player, @NotNull FocusTarget target) {
		FocusTarget before = targets.put(player.getUniqueId(), target);
		if (before != null) player.send(before.left());

		player.send(target.entered());
	}

	@Override
	public void leave(@NotNull SocialismusPlayer player) {
		FocusTarget before = targets.remove(player.getUniqueId());
		if (before != null) player.send(before.left());
	}

	@Override
	public @NotNull Optional<FocusTarget> current(@NotNull SocialismusPlayer player) {
		return Optional.ofNullable(targets.get(player.getUniqueId()));
	}

	@Override
	public void close(@NotNull String module) {
		targets.forEach((player, target) -> {
			if (!target.module().equals(module) || !targets.remove(player, target)) return;

			players.getPlayerData(player).ifPresent(online -> online.send(target.left()));
		});
	}

	/**
	 * After the modules that take a message out of chat themselves.
	 */
	@SocialisticEvent(EventOrder.HIGHEST)
	public void onChat(ChatReceivedEvent event) {
		ChatMessage message = event.getChatMessage();
		if (event.isCancelled() || message.getChat() != null) return;

		current(message.getSender()).ifPresent(target -> {
			// Taken out first: when the target fails, nobody reads what was meant for a few.
			event.setCancelled(true);
			event.setCancelled(!target.take(message));
		});
	}

	@SocialisticEvent
	public void onPlayerRemoved(SocialismusPlayerRemovedEvent event) {
		targets.remove(event.getPlayer().getUniqueId());
	}
}
