package me.whereareiam.socialismus.module.dialogue.api.store;

import me.whereareiam.socialismus.module.dialogue.api.model.conversation.Conversation;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.ConversationKey;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Who writes with whom. A conversation expires once it has not been saved for the time given with its last save; an
 * expired conversation is never returned again.
 */
public interface ConversationStore {
	/**
	 * Returns the conversation of two participants.
	 *
	 * @param key the key of both
	 * @return the conversation, or empty when there is none or it expired
	 */
	@NotNull Optional<Conversation> find(@NotNull ConversationKey key);

	/**
	 * Returns the conversations a participant takes part in.
	 *
	 * @param participant the participant's unique id
	 * @return their conversations that have not expired, in no particular order
	 */
	@NotNull List<Conversation> of(@NotNull UUID participant);

	/**
	 * Saves a new conversation or the change of an existing one, replacing what was saved under its key.
	 *
	 * @param conversation the conversation
	 * @param ttl          how long it lasts from now unless it is saved again
	 */
	void save(@NotNull Conversation conversation, @NotNull Duration ttl);

	/**
	 * Removes a conversation; nothing happens when there is none.
	 *
	 * @param key the key of both participants
	 */
	void delete(@NotNull ConversationKey key);
}
