package me.whereareiam.socialismus.service.chat.focus;

import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import org.jetbrains.annotations.NotNull;

/**
 * Something a player's chat can be {@linkplain ChatFocus switched} to, such as a conversation with one player.
 */
public interface FocusTarget {
	/**
	 * Returns the module the target is from.
	 *
	 * @return the module's id
	 */
	@NotNull String module();

	/**
	 * Returns what a player is told whose chat goes to the target now.
	 *
	 * @return the text
	 */
	@NotNull Message entered();

	/**
	 * Returns what a player is told whose chat goes to the target no longer.
	 *
	 * @return the text
	 */
	@NotNull Message left();

	/**
	 * Takes what a player wrote. The target either sends it itself, or gives the message its chat and lets it go on.
	 * A message whose target fails is sent nowhere, so what was meant for a few never reaches everyone.
	 *
	 * @param message the message as the player wrote it, without a chat
	 * @return whether the message goes on through chat, in the chat the target gave it
	 */
	boolean take(@NotNull ChatMessage message);
}
