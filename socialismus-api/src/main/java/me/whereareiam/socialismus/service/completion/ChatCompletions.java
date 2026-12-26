package me.whereareiam.socialismus.service.completion;

import org.jetbrains.annotations.NotNull;

/**
 * Offers players words to complete while they type in chat, joined from every {@linkplain ChatCompletionSource source}:
 *
 * <pre>{@code
 * ChatCompletionSource shortcuts = player -> List.of(":smile:", ":heart:");
 * completions.add(shortcuts);      // in enable
 * completions.remove(shortcuts);   // in disable
 * }</pre>
 *
 * <p>The sources are asked when a player joins, after a reload and every few seconds, and a player's client hears only
 * of changes. Only game servers whose clients take such words offer them, as Paper does; elsewhere no source is asked.
 */
public interface ChatCompletions {
	/**
	 * Adds a source; its words are offered from the next time the sources are asked.
	 *
	 * @param source the source
	 */
	void add(@NotNull ChatCompletionSource source);

	/**
	 * Removes a source; its words are taken back the next time the sources are asked.
	 *
	 * @param source the source
	 */
	void remove(@NotNull ChatCompletionSource source);
}
