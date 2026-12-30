package me.whereareiam.socialismus.service.chat;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

/**
 * Optional native delivery hook allowing a platform to send a chat message tagged with its history id (for example
 * to a client companion mod that supports surgical message deletion).
 */
public interface ChatMessageDelivery {
	/**
	 * Attempts to deliver a tagged chat message to the recipient.
	 *
	 * @param recipient the player receiving the message
	 * @param messageId the chat history id of the message
	 * @param message   the rendered message
	 * @return {@code true} if sent natively; {@code false} to fall back to {@link SocialismusPlayer#sendMessage(Component)}
	 */
	boolean send(@NotNull SocialismusPlayer recipient, int messageId, @NotNull Component message);
}
