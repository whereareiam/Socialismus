package me.whereareiam.socialismus.service.completion;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * Knows words a player may want to complete while typing in chat, such as the tags or shortcuts a module lets them
 * write. A module adds its source to {@link ChatCompletions}, which decides when to ask.
 */
@FunctionalInterface
public interface ChatCompletionSource {
	/**
	 * Returns the words to offer a player now. It is asked every few seconds for every player, so it answers from what
	 * it holds in memory.
	 *
	 * @param player the player, hosted by this server
	 * @return the words, such as {@code @everyone}
	 */
	@NotNull Collection<String> words(@NotNull SocialismusPlayer player);
}
