package me.whereareiam.socialismus.integration.statistics.metric;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.Constants;
import me.whereareiam.socialismus.config.ConfigurationTypeResolver;
import me.whereareiam.socialismus.integration.Integration;
import me.whereareiam.socialismus.integration.statistics.OfficialModules;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.socialismus.type.PlatformType;
import me.whereareiam.socialismus.type.PluginType;
import me.whereareiam.statistica.common.StatisticaBuilder;
import me.whereareiam.statistica.metric.MetricSet;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Declares what Socialismus sends: how a server is set up and how many messages its players sent since the last
 * submission.
 * <p>
 * Only values Socialismus itself defines are sent: enum constants, its own versions, and the names of its own modules
 * and integrations, with third-party ones counted as {@code custom}. No name of a player, chat or server leaves the
 * server.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class StatisticsMetrics {
	/** The bStats charts that are older than the metrics' ids, under the names their history is kept by. */
	private static final Map<String, String> CHARTS = Map.of(
			"plugin_type", "pluginType",
			"detailed_plugin_version", "detailedPluginVersion",
			"config_type", "configType",
			"chat_count", "chatCount"
	);
	/** Those only a game server sends. */
	private static final Map<String, String> SERVER_CHARTS = Map.of(
			"platform_type", "platformType",
			"server_version", "serverVersion"
	);
	private static final String INTEGRATIONS = "me.whereareiam.socialismus.integration.";

	private final @NotNull ChatContainerService chats;
	private final @NotNull ConfigurationTypeResolver configurationType;
	private final @NotNull Provider<Set<Integration>> integrations;
	private final @NotNull OfficialModules modules;
	private final @NotNull ChatActivity activity;

	/**
	 * Declares the metrics Socialismus sends.
	 *
	 * @param statistica the statistics to declare them on
	 */
	public void declare(@NotNull StatisticaBuilder<?> statistica) {
		statistica.metrics(create());

		CHARTS.forEach(statistica::bstatsChart);
		if (PlatformType.isGameServer()) SERVER_CHARTS.forEach(statistica::bstatsChart);
	}

	private @NotNull MetricSet create() {
		MetricSet.Builder metrics = MetricSet.builder()
				.string("plugin_type", () -> PluginType.getType().name())
				.groupedMap("detailed_plugin_version", () -> version(Constants.VERSION))
				.string("config_type", () -> configurationType.getConfigurationType().name())
				.string("chat_count", this::chatCount)
				.stringList("modules", modules::names)
				.stringList("integrations", this::integrations)
				.number("messages_sent", activity.getMessages());

		// A proxy has no game version, and its platform says no more than its plugin type.
		if (!PlatformType.isGameServer()) return metrics.build();

		return metrics
				.string("platform_type", () -> PlatformType.getType().name())
				.string("server_version", () -> Constants.SERVER_VERSION.name())
				.build();
	}

	/**
	 * Groups a version of Socialismus by whether it was released.
	 *
	 * @param version the version, such as {@code 2.0.0-RC7} or {@code 2.0.0-dev.508+3293b6e}
	 * @return the version, counted once, below {@code release} or {@code dev}
	 */
	static @NotNull Map<String, Map<String, Integer>> version(@NotNull String version) {
		return Map.of(version.contains("-dev.") ? "dev" : "release", Map.of(version, 1));
	}

	private @NotNull String chatCount() {
		int count = chats.getChats().size();

		return count == 0 ? "NONE" : String.valueOf(count);
	}

	private @NotNull List<String> integrations() {
		return integrations.get().stream()
				.map(integration -> integration.getClass().getName().startsWith(INTEGRATIONS)
						? integration.getName()
						: OfficialModules.CUSTOM)
				.distinct()
				.toList();
	}
}
