package me.whereareiam.socialismus.writing;

import me.whereareiam.socialismus.model.condition.Recordings;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Something that holds a text a player wrote, such as a chat message. Handlers change its content directly, so
 * whatever reads it in between, such as a condition about the message, sees the text as it stands.
 */
public interface Written {
	/**
	 * Returns the player who wrote the text.
	 *
	 * @return the player, hosted by this server
	 */
	SocialismusPlayer getSender();

	/**
	 * Returns the text.
	 *
	 * @return the text
	 */
	Component getContent();

	/**
	 * Replaces the text.
	 *
	 * @param content the text
	 */
	void setContent(Component content);

	/**
	 * Returns what is recorded once the text was sent, and only then.
	 *
	 * @return the recordings
	 */
	@NotNull Recordings recordings();

	/**
	 * Returns which part of its place the text was written in, such as the id of its chat.
	 *
	 * @return the channel, empty where the place has none
	 */
	default @NotNull Optional<String> channel() {
		return Optional.empty();
	}

	/**
	 * Returns whether this text is meant only for those it is sent to, wherever it was written, such as a chat message
	 * for the members of a private group. What is written in a {@linkplain WritingPlace#confidential() confidential
	 * place} is so without saying it.
	 *
	 * @return whether nobody else may be shown it, the staff included
	 */
	default boolean isConfidential() {
		return false;
	}
}
