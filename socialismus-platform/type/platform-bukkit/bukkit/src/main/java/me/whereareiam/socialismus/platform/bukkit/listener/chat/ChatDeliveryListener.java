package me.whereareiam.socialismus.platform.bukkit.listener.chat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.chat.ChatDeliveredEvent;
import me.whereareiam.socialismus.listener.DynamicListener;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.chat.render.ChatRenderService;
import me.whereareiam.socialismus.service.container.ChatHistoryContainerService;
import me.whereareiam.socialismus.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Sends each player their own view of a message, with its clicks, hover texts and parts that differ per player, which
 * the strings of the server's chat event cannot carry.
 * <p>
 * It runs at the event's last step, so what the other plugins decided holds: a cancelled message reaches nobody, an
 * edited one goes out as they wrote it, and a removed recipient gets none. The players it sent the message to are taken
 * off the event, so the server sends it to nobody twice and still writes it to the console.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = {@Inject})
public class ChatDeliveryListener implements DynamicListener<AsyncPlayerChatEvent> {
	private final ChatRenderService chatRenderService;
	private final ChatHistoryContainerService chatHistory;
	private final PlayerRegistry playerRegistry;
	private final EventManager eventManager;

	// The events another plugin ended before their last step are forgotten with the event.
	private final Map<AsyncPlayerChatEvent, Delivery> deliveries = Collections.synchronizedMap(new WeakHashMap<>());

	/**
	 * Remembers the message an event carries, once its format and text are written into the event.
	 *
	 * @param event   the event
	 * @param message the message
	 */
	void expect(@NotNull AsyncPlayerChatEvent event, @NotNull FormattedChatMessage message) {
		deliveries.put(event, new Delivery(message, event.getFormat(), event.getMessage()));
	}

	@Override
	public void onEvent(AsyncPlayerChatEvent event) {
		Delivery delivery = deliveries.remove(event);
		if (delivery == null) return;

		FormattedChatMessage message = delivery.message();
		if (event.isCancelled()) {
			chatHistory.removeMessage(message.getId());
			return;
		}

		deliver(event, delivery);
		eventManager.call(new ChatDeliveredEvent(message));
	}

	private void deliver(AsyncPlayerChatEvent event, Delivery delivery) {
		FormattedChatMessage message = delivery.message();
		boolean edited = !event.getMessage().equals(delivery.text());
		if (edited) message.setContent(ComponentUtil.getLEGACY_SECTION_SERIALIZER().deserialize(event.getMessage()));

		Map<Player, SocialismusPlayer> recipients = new HashMap<>();
		for (Player player : event.getRecipients())
			playerRegistry.getPlayerData(player.getUniqueId()).ifPresent(recipient -> recipients.put(player, recipient));
		message.setRecipients(List.copyOf(recipients.values()));

		// Another plugin worded the line itself, so its line goes out as the server sends it.
		if (!event.getFormat().equals(delivery.format())) return;

		recipients.values().forEach(recipient -> recipient.sendMessage(edited
				// What the other plugin wrote is already rendered.
				? chatRenderService.renderFormat(message, recipient, message.getContent())
				: chatRenderService.render(message, recipient)));
		event.getRecipients().removeAll(recipients.keySet());
	}

	private record Delivery(FormattedChatMessage message, String format, String text) {
	}
}
