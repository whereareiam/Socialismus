package me.whereareiam.socialismus.service.chat;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * Removes sent chat messages directly on clients (for example through a client mod packet), without clearing chat and
 * replaying the history.
 */
public interface MessageRetractor {
	/**
	 * Attempts to retract the given chat message ids from players' screens.
	 *
	 * @param messageIds the ids of the messages that were removed from history
	 * @return {@code true} if handled natively; {@code false} to fall back to clearing and resending chat history
	 */
	boolean retract(@NotNull Collection<Integer> messageIds);
}
