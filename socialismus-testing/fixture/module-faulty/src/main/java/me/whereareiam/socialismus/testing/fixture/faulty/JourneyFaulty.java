package me.whereareiam.socialismus.testing.fixture.faulty;

import com.google.inject.Inject;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.chat.ChatBroadcastEvent;
import me.whereareiam.socialismus.event.chat.ChatReceivedEvent;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import org.jetbrains.annotations.NotNull;

/**
 * The module that fails when a player writes {@code fail}: first it calls an event without its message, which fails
 * Socialismus's own listeners, then it fails itself with what the player wrote.
 */
public final class JourneyFaulty implements SocialisticModule, EventListener {
	private final EventManager events;

	@Inject
	public JourneyFaulty(EventManager events) {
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

	@SocialisticEvent
	public void onChat(ChatReceivedEvent event) {
		String written = event.getChatMessage().getContent().toString();
		if (!written.contains("fail")) return;

		events.call(new ChatBroadcastEvent(null, false));
		throw new IllegalStateException("JourneyFaulty failed on " + written);
	}
}
