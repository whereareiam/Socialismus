package me.whereareiam.socialismus.platform.neoforge.listener;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.common.CommonListenerRegistrar;
import me.whereareiam.socialismus.listener.DynamicListener;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.Event;
import me.whereareiam.socialismus.model.config.Settings;
import me.whereareiam.socialismus.platform.neoforge.listener.activity.PlayerWorldChangeListener;
import me.whereareiam.socialismus.platform.neoforge.listener.chat.PlayerChatListener;
import me.whereareiam.socialismus.platform.neoforge.listener.connection.PlayerJoinListener;
import me.whereareiam.socialismus.platform.neoforge.listener.connection.PlayerQuitListener;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@Singleton
public class NeoForgeListenerRegistrar extends CommonListenerRegistrar {
	private final Injector injector;

	@Inject
	public NeoForgeListenerRegistrar(Injector injector, Provider<Settings> settingsProvider) {
		super(settingsProvider);
		this.injector = injector;
	}

	@Override
	public void registerListeners() {
		registerListener(ServerChatEvent.class, injector.getInstance(PlayerChatListener.class));
		registerListener(PlayerEvent.PlayerChangedDimensionEvent.class, injector.getInstance(PlayerWorldChangeListener.class));
		registerListener(PlayerEvent.PlayerLoggedInEvent.class, injector.getInstance(PlayerJoinListener.class));
		registerListener(PlayerEvent.PlayerLoggedOutEvent.class, injector.getInstance(PlayerQuitListener.class));
	}

	@Override
	public <T> void registerListener(Class<T> eventClass, DynamicListener<T> listener) {
		Event configured = settings.get().getListeners().getEvents().get(eventClass.getName());
		if (configured == null || !configured.isRegister()) return;
		Logger.debug("Registering listener for event " + eventClass.getName());

		NeoForge.EVENT_BUS.addListener(of(determinePriority(eventClass)), false, eventClass.asSubclass(net.neoforged.bus.api.Event.class),
				event -> listener.onEvent(eventClass.cast(event)));
	}

	// NeoForge calls its highest priority first, Socialismus's settings name the first LOWEST, as Bukkit does.
	private static EventPriority of(me.whereareiam.socialismus.type.EventPriority priority) {
		return switch (priority) {
			case LOWEST -> EventPriority.HIGHEST;
			case LOW -> EventPriority.HIGH;
			case NORMAL -> EventPriority.NORMAL;
			case HIGH -> EventPriority.LOW;
			case HIGHEST -> EventPriority.LOWEST;
		};
	}
}
