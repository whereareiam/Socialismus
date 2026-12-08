package me.whereareiam.socialismus.service.chat.render;

import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import net.kyori.adventure.text.Component;

/**
 * Renders a chat line for each reader: the chat's format in the reader's language, about the player who wrote it, so
 * the format's placeholders are the writer's, with what they wrote as {@code {message}} and the chat placeholders'
 * pieces as their values.
 */
public interface ChatRenderService {
	/**
	 * Renders the whole line for a reader.
	 *
	 * @param message   the formatted message
	 * @param recipient the reader; the console and other viewers that are no player read it as its writer does
	 * @return the line
	 */
	Component render(FormattedChatMessage message, SocialismusPlayer recipient);

	/**
	 * Renders what the writer wrote for a reader, after the transformers, such as mentions, have changed it.
	 *
	 * @param message   the formatted message
	 * @param recipient the reader
	 * @return the content
	 */
	Component renderMessage(FormattedChatMessage message, SocialismusPlayer recipient);

	/**
	 * Renders the format for a reader with a content of the caller's as {@code {message}}, such as a placeholder the
	 * server's own chat fills in.
	 *
	 * @param message   the formatted message
	 * @param recipient the reader
	 * @param content   what stands for {@code {message}}
	 * @return the line
	 */
	Component renderFormat(FormattedChatMessage message, SocialismusPlayer recipient, Component content);
}
