package me.whereareiam.socialismus.module.essentials.api.playtime;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/**
 * Reads how long a player had played on this server when they joined; from there on Essentials counts itself.
 */
public interface PlaytimeSource {
	/**
	 * Returns how long an online player has played on this server so far.
	 *
	 * @param player the player
	 * @return the time, empty while the server does not know the player yet, such as in the middle of their join
	 */
	@NotNull Optional<Duration> played(@NotNull UUID player);
}
