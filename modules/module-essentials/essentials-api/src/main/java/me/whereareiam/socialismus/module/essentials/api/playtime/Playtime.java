package me.whereareiam.socialismus.module.essentials.api.playtime;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.UUID;

/**
 * How long players have played, held in memory so a chat can ask while it handles a message.
 */
public interface Playtime {
	/**
	 * Returns how long a player has played on all servers that share it.
	 *
	 * @param player the player
	 * @return the time
	 */
	@NotNull Duration everywhere(@NotNull UUID player);

	/**
	 * Returns how long a player has played on this server.
	 *
	 * @param player the player
	 * @return the time
	 */
	@NotNull Duration here(@NotNull UUID player);
}
