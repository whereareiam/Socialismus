package me.whereareiam.socialismus.module.essentials.platform.bukkit;

import me.whereareiam.socialismus.module.essentials.api.playtime.PlaytimeSource;
import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/**
 * Reads the game's own playtime statistic on Paper, Folia and Spigot, so it includes the time before Essentials was
 * installed.
 */
public final class BukkitPlaytime implements PlaytimeSource {
	private static final int MILLIS_PER_TICK = 50;

	@Override
	public @NotNull Optional<Duration> played(@NotNull UUID player) {
		// Despite its name the statistic counts ticks.
		return Optional.ofNullable(Bukkit.getPlayer(player))
				.map(online -> Duration.ofMillis((long) online.getStatistic(Statistic.PLAY_ONE_MINUTE) * MILLIS_PER_TICK));
	}
}
