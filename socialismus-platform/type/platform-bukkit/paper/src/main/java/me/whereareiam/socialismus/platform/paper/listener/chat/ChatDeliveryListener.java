package me.whereareiam.socialismus.platform.paper.listener.chat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.papermc.paper.event.player.AsyncChatEvent;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.chat.ChatDeliveredEvent;
import me.whereareiam.socialismus.listener.DynamicListener;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.platform.paper.renderer.DeliveryRenderer;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Tells when a message went out. Paper sends the lines itself once its chat event is over and says nothing when it is
 * done, so this watches it render them.
 * <p>
 * It runs at the event's last step, so what the other plugins decided holds: a cancelled message is not delivered, and
 * the viewers and the renderer are the ones they left.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ChatDeliveryListener implements DynamicListener<AsyncChatEvent> {
	private final EventManager eventManager;

	// The events another plugin ended before their last step are forgotten with the event.
	private final Map<AsyncChatEvent, FormattedChatMessage> messages = Collections.synchronizedMap(new WeakHashMap<>());

	/**
	 * Remembers the message an event carries.
	 *
	 * @param event   the event
	 * @param message the message
	 */
	void expect(@NotNull AsyncChatEvent event, @NotNull FormattedChatMessage message) {
		messages.put(event, message);
	}

	@Override
	public void onEvent(AsyncChatEvent event) {
		FormattedChatMessage message = messages.remove(event);
		if (message == null || event.isCancelled()) return;

		ChatDeliveredEvent delivered = new ChatDeliveredEvent(message);
		// Nothing is rendered for nobody.
		if (event.viewers().isEmpty()) {
			eventManager.call(delivered);
			return;
		}

		event.renderer(new DeliveryRenderer(event.renderer(), event.viewers(), () -> eventManager.call(delivered)));
	}
}
