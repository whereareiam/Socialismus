package me.whereareiam.socialismus.module.dialogue.api.model.conversation;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Names the conversation of two participants by their unique ids, whichever comes first and whatever they are called.
 */
@Value
public class ConversationKey {
	/**
	 * The unique id that sorts first.
	 */
	@NotNull UUID first;

	/**
	 * The unique id that sorts second.
	 */
	@NotNull UUID second;

	private ConversationKey(UUID first, UUID second) {
		this.first = first;
		this.second = second;
	}

	/**
	 * Returns the key of two participants.
	 *
	 * @param one   the unique id of one
	 * @param other the unique id of the other
	 * @return the same key for either order
	 */
	public static @NotNull ConversationKey of(@NotNull UUID one, @NotNull UUID other) {
		return one.compareTo(other) <= 0 ? new ConversationKey(one, other) : new ConversationKey(other, one);
	}

	/**
	 * Returns the key as text, both unique ids joined by {@code /}.
	 */
	@Override
	public @NotNull String toString() {
		return first + "/" + second;
	}
}
