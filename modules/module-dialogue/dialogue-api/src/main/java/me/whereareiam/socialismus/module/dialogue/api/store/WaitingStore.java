package me.whereareiam.socialismus.module.dialogue.api.store;

import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

/**
 * The messages that wait for players who were away when they were sent. How many there may be is Dialogue's rule, not
 * the store's.
 */
public interface WaitingStore {
	/**
	 * Keeps a message for its recipient.
	 *
	 * @param message  the message
	 * @param lifetime how long it waits before it is dropped
	 */
	void add(@NotNull Message message, @NotNull Duration lifetime);

	/**
	 * Returns what waits for a player.
	 *
	 * @param recipient the player's unique id
	 * @return the messages, the oldest first
	 */
	@NotNull List<Message> of(@NotNull UUID recipient);

	/**
	 * Drops a message, such as one that was read; nothing happens when it is gone.
	 *
	 * @param message the message
	 */
	void remove(@NotNull Message message);
}
