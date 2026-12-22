package me.whereareiam.socialismus.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.Constants;
import me.whereareiam.socialismus.model.Event;
import me.whereareiam.socialismus.model.config.Settings;
import me.whereareiam.socialismus.type.EventPriority;
import me.whereareiam.socialismus.type.PlatformType;
import me.whereareiam.socialismus.type.PluginType;
import me.whereareiam.socialismus.type.Version;

import java.util.HashMap;
import java.util.Map;

@Singleton
public class SettingsDefaults implements DefaultsProvider<Settings> {
	@Override
	public Settings supply(Settings settings) {
		settings.setLevel(2);

		Settings.Language language = new Settings.Language();
		language.setFallback("en");
		language.setPlayers(Settings.Language.Players.CLIENT);
		settings.setLanguage(language);

		Settings.Vanilla vanilla = new Settings.Vanilla();
		vanilla.setJoinMessage(false);
		vanilla.setQuitMessage(false);
		vanilla.setSending(true);
		settings.setVanilla(vanilla);

		Settings.Listeners listeners = new Settings.Listeners();
		if (PlatformType.isProxy())
			listeners.setEvents(getPrioritiesForProxy());

		// The events the jar listens to: the BUKKIT jar listens to Bukkit's events on Paper too.
		if (PlatformType.isAtLeast(PlatformType.PAPER) && PluginType.getType() == PluginType.PAPER)
			listeners.setEvents(getPrioritiesForPaper());
		else if (PlatformType.isAtLeast(PlatformType.BUKKIT))
			listeners.setEvents(getPrioritiesForBukkit());

		if (PlatformType.getType() == PlatformType.NEOFORGE)
			listeners.setEvents(getPrioritiesForNeoForge());

		settings.setListeners(listeners);
		return settings;
	}

	private Map<String, Event> getPrioritiesForBukkit() {
		Map<String, Event> priorities = new HashMap<>();
		Event event = Event.builder().register(true).priority(EventPriority.LOWEST).build();

		priorities.put("org.bukkit.event.player.PlayerJoinEvent", event);
		priorities.put("org.bukkit.event.player.PlayerQuitEvent", event);
		priorities.put("org.bukkit.event.player.PlayerChangedWorldEvent", event);
		priorities.put("org.bukkit.event.player.AsyncPlayerChatEvent", event);
		return priorities;
	}

	private Map<String, Event> getPrioritiesForPaper() {
		Map<String, Event> priorities = new HashMap<>();
		Event event = Event.builder().register(true).priority(EventPriority.LOWEST).build();

		priorities.put("org.bukkit.event.player.PlayerJoinEvent", event);
		priorities.put("org.bukkit.event.player.PlayerQuitEvent", event);
		priorities.put("org.bukkit.event.player.PlayerChangedWorldEvent", event);
		priorities.put("io.papermc.paper.event.player.AsyncChatEvent", event);

		if (Constants.SERVER_VERSION.isAtLeast(Version.V_1_21_6))
			priorities.put("io.papermc.paper.event.connection.configuration.PlayerConnectionInitialConfigureEvent", event);

		return priorities;
	}

	private Map<String, Event> getPrioritiesForNeoForge() {
		Map<String, Event> priorities = new HashMap<>();
		Event event = Event.builder().register(true).priority(EventPriority.LOWEST).build();

		priorities.put("net.neoforged.neoforge.event.ServerChatEvent", event);
		priorities.put("net.neoforged.neoforge.event.entity.player.PlayerEvent$PlayerLoggedInEvent", event);
		priorities.put("net.neoforged.neoforge.event.entity.player.PlayerEvent$PlayerLoggedOutEvent", event);
		priorities.put("net.neoforged.neoforge.event.entity.player.PlayerEvent$PlayerChangedDimensionEvent", event);
		return priorities;
	}

	private Map<String, Event> getPrioritiesForProxy() {
		Map<String, Event> priorities = new HashMap<>();
		Event event = Event.builder().register(true).priority(EventPriority.LOWEST).build();

		priorities.put("com.velocitypowered.api.event.player.ServerPostConnectEvent", event);
		priorities.put("com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent", event);
		priorities.put("com.velocitypowered.api.event.player.PlayerChatEvent", event);
		priorities.put("com.velocitypowered.api.event.connection.DisconnectEvent", event);
		return priorities;
	}
}
