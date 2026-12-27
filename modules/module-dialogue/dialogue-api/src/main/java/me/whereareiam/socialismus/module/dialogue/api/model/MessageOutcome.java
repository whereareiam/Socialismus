package me.whereareiam.socialismus.module.dialogue.api.model;

import me.whereareiam.semantica.Message;
import org.jetbrains.annotations.NotNull;

/**
 * What became of a private message a {@link me.whereareiam.socialismus.module.dialogue.api.MessageProvider} was given.
 */
public sealed interface MessageOutcome {
	/**
	 * The recipient was shown the message.
	 */
	record Delivered() implements MessageOutcome {
	}

	/**
	 * The recipient is away; the message is kept for them.
	 */
	record Waiting() implements MessageOutcome {
	}

	/**
	 * Nobody gets the message, and nothing of it is kept.
	 *
	 * @param reason why, as its sender is told
	 */
	record Refused(@NotNull Message reason) implements MessageOutcome {
	}

	/**
	 * Returns whether the message was taken: delivered or kept.
	 *
	 * @return whether it belongs to the conversation now
	 */
	default boolean isTaken() {
		return !(this instanceof Refused);
	}
}
