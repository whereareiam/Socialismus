package me.whereareiam.socialismus.platform.bukkit.listener;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.common.CommonListenerRegistrar;
import me.whereareiam.socialismus.listener.DynamicListener;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.config.Settings;
import me.whereareiam.socialismus.platform.bukkit.listener.chat.ChatDeliveryListener;
import me.whereareiam.socialismus.platform.bukkit.listener.chat.PlayerChatListener;
import me.whereareiam.socialismus.platform.bukkit.listener.connection.PlayerJoinListener;
import me.whereareiam.socialismus.platform.bukkit.common.listener.activity.PlayerWorldChangeListener;
import me.whereareiam.socialismus.platform.bukkit.common.listener.connection.PlayerQuitListener;
import me.whereareiam.socialismus.platform.bukkit.common.util.BukkitUtil;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;

@Singleton
public class BukkitListenerRegistrar extends CommonListenerRegistrar {
	private final Injector injector;
	private final Plugin plugin;
	private final PluginManager pluginManager;

	@Inject
	public BukkitListenerRegistrar(
			Injector injector,
			Provider<Settings> settingsProvider,
			Plugin plugin,
			PluginManager pluginManager
	) {
		super(settingsProvider);
		this.injector = injector;
		this.plugin = plugin;
		this.pluginManager = pluginManager;
	}

	@Override
	public void registerListeners() {
		registerListener(AsyncPlayerChatEvent.class, injector.getInstance(PlayerChatListener.class));
		// After every plugin that edits or cancels the message, whatever priority the settings give the event.
		register(AsyncPlayerChatEvent.class, injector.getInstance(ChatDeliveryListener.class), EventPriority.MONITOR);
		registerListener(PlayerChangedWorldEvent.class, injector.getInstance(PlayerWorldChangeListener.class));
		registerListener(PlayerQuitEvent.class, injector.getInstance(PlayerQuitListener.class));
		registerListener(PlayerJoinEvent.class, injector.getInstance(PlayerJoinListener.class));
	}

	@Override
	public <T> void registerListener(Class<T> eventClass, DynamicListener<T> listener) {
		if (settings.get().getListeners().getEvents().get(eventClass.getName()) == null
				|| !settings.get().getListeners().getEvents().get(eventClass.getName()).isRegister()) return;
		Logger.debug("Registering listener for event " + eventClass.getName());
		register(eventClass, listener, BukkitUtil.of(determinePriority(eventClass)));
	}

	@SuppressWarnings("unchecked")
	private <T> void register(Class<T> eventClass, DynamicListener<T> listener, EventPriority priority) {

		pluginManager.registerEvent(
				(Class<? extends Event>) eventClass,
				new Listener() {},
				priority,
				(l, e) -> listener.onEvent(eventClass.cast(e)),
				plugin
		);
	}
}
