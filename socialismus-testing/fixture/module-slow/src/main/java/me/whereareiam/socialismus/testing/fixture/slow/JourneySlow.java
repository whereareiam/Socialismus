package me.whereareiam.socialismus.testing.fixture.slow;

import com.google.inject.Inject;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.base.EventOrder;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.chat.ChatBroadcastEvent;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import org.jetbrains.annotations.NotNull;

/**
 * The module that takes its time with a message holding {@code slowly}, as a busy server does: it goes out two seconds
 * late. It listens last, and starts after Chatter, so every other listener knows of the message by then.
 */
public final class JourneySlow implements SocialisticModule, EventListener {
	private static final long PAUSE = 2_000;

	private final EventManager events;

	@Inject
	public JourneySlow(EventManager events) {
		this.events = events;
	}

	@Override
	public void enable(@NotNull ModuleContext context) {
		events.register(this);
	}

	@Override
	public void disable() {
		events.unregister(this);
	}

	@SocialisticEvent(EventOrder.HIGHEST)
	public void onBroadcast(ChatBroadcastEvent event) throws InterruptedException {
		if (event.getChatMessage().getContent().toString().contains("slowly")) Thread.sleep(PAUSE);
	}
}
