package me.whereareiam.socialismus.module.dialogue.api.model.conversation;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * That two participants write to each other, which {@code /reply} answers. It holds none of their messages and never
 * changes; {@link #active} and {@link #openedBy} return a new one.
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {
	/**
	 * One participant.
	 */
	private Participant first;

	/**
	 * The other participant.
	 */
	private Participant second;

	/**
	 * When the latest message was sent.
	 */
	private Instant lastActivity;

	/**
	 * When a participant last read what waited for them, by their unique id.
	 */
	private Map<UUID, Instant> opened = Map.of();

	/**
	 * Creates a conversation nobody had to open yet.
	 *
	 * @param first        one participant
	 * @param second       the other participant
	 * @param lastActivity when the latest message was sent
	 */
	public Conversation(@NotNull Participant first, @NotNull Participant second, @NotNull Instant lastActivity) {
		this(first, second, lastActivity, Map.of());
	}

	/**
	 * Returns the key of the two participants.
	 *
	 * @return the key the conversation is kept under
	 */
	public @NotNull ConversationKey key() {
		return ConversationKey.of(first.getUniqueId(), second.getUniqueId());
	}

	/**
	 * Returns the participant who is not the given one.
	 *
	 * @param participant the unique id of one participant
	 * @return the other
	 */
	public @NotNull Participant partnerOf(@NotNull UUID participant) {
		return first.is(participant) ? second : first;
	}

	/**
	 * Returns when a participant last had to do with the conversation: a message was sent, or they read one that waited.
	 *
	 * @param participant the participant's unique id
	 * @return the later of both
	 */
	public @NotNull Instant activeFor(@NotNull UUID participant) {
		Instant read = opened.get(participant);

		return read == null || read.isBefore(lastActivity) ? lastActivity : read;
	}

	/**
	 * Returns the conversation after a message was sent in it.
	 *
	 * @param at when
	 * @return the conversation
	 */
	public @NotNull Conversation active(@NotNull Instant at) {
		return new Conversation(first, second, at, opened);
	}

	/**
	 * Returns the conversation after a participant read what waited for them.
	 *
	 * @param participant the participant's unique id
	 * @param at          when
	 * @return the conversation
	 */
	public @NotNull Conversation openedBy(@NotNull UUID participant, @NotNull Instant at) {
		Map<UUID, Instant> times = new HashMap<>(opened);
		times.put(participant, at);

		return new Conversation(first, second, lastActivity, Map.copyOf(times));
	}
}
