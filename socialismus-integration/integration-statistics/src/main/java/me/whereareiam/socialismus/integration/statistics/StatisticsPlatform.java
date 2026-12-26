package me.whereareiam.socialismus.integration.statistics;

import me.whereareiam.statistica.common.StatisticaBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * What a platform provides for Socialismus's statistics.
 */
public interface StatisticsPlatform {
	/**
	 * Starts the configuration of Socialismus's statistics on this platform, with the platform's bStats id set where
	 * bStats supports the platform.
	 *
	 * @return a new builder
	 */
	@NotNull StatisticaBuilder<?> builder();

	/**
	 * Returns the class loaders that hold Socialismus where the platform does not load it as the plugin itself, as the
	 * BUKKIT jar's bootstrap does, so the errors of its classes count as its own.
	 *
	 * @return the class loaders, none by default
	 */
	default @NotNull List<ClassLoader> classLoaders() {
		return List.of();
	}
}
