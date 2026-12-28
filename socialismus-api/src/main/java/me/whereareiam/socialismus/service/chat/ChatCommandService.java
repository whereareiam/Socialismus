package me.whereareiam.socialismus.service.chat;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * Players writing in a chat through its command, such as {@code /staff}, which a {@code COMMAND} trigger of the chat
 * names.
 */
public interface ChatCommandService {
	/**
	 * Writes in a chat for a player. The player is told when the chat has no command any more, such as after a reload,
	 * or does not take them.
	 *
	 * @param player the player
	 * @param chatId the chat's identifier
	 * @param text   what they write
	 */
	void write(@NotNull SocialismusPlayer player, @NotNull String chatId, @NotNull String text);

	/**
	 * Switches what a player writes in chat to a chat, or back when it goes there already. A player the chat does not
	 * take is told why and not switched; one it only makes wait is.
	 *
	 * @param player the player
	 * @param chatId the chat's identifier
	 */
	void toggle(@NotNull SocialismusPlayer player, @NotNull String chatId);
}
