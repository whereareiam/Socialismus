package me.whereareiam.socialismus.testing.fixture.withholder;

import com.google.inject.Inject;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.chat.ChatBroadcastEvent;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import org.jetbrains.annotations.NotNull;

/**
 * The module that cancels the broadcast of every message with {@code withhold} in it.
 */
public final class JourneyWithholder implements SocialisticModule, EventListener {
	private final EventManager events;

	@Inject
	public JourneyWithholder(EventManager events) {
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
	public void onBroadcast(ChatBroadcastEvent event) {
		if (event.getChatMessage().getContent().toString().contains("withhold")) event.setCancelled(true);
	}
}
