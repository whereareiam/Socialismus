package me.whereareiam.socialismus.integration.statistics.metric;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.base.EventOrder;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.chat.ChatBroadcastEvent;
import me.whereareiam.statistica.metric.Counter;
import org.jetbrains.annotations.NotNull;

/**
 * Counts the chat messages players of this server sent. A message another server of the network relays is counted
 * there.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class ChatActivity implements EventListener {
	private final @NotNull EventManager eventManager;
	@Getter
	private final @NotNull Counter messages = new Counter();

	/** Starts counting. */
	public void start() {
		eventManager.register(this);
	}

	/** Stops counting. */
	public void stop() {
		eventManager.unregister(this);
	}

	@SocialisticEvent(EventOrder.HIGHEST)
	public void onBroadcast(@NotNull ChatBroadcastEvent event) {
		if (event.isCancelled() || !event.getChatMessage().getSender().isHostedHere()) return;

		messages.increment();
	}
}
