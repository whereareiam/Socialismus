package me.whereareiam.socialismus.service.chat.focus;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Where what a player writes in chat goes while they switched it away from the chats, such as into a private
 * conversation. A player has one target at a time, whichever module it is from, and writes to it until they leave it,
 * leave the server, or its module stops.
 *
 * <pre>{@code
 * // in the command that switches
 * focus.enter(player, new Conversation(partner));
 *
 * // in disable
 * focus.close("dialogue");
 * }</pre>
 *
 * <p>Only what is written in chat is switched, whatever it starts with: a chat's symbol is part of the text then.
 * A message that already names its chat, such as one a command writes, goes where it says.
 */
public interface ChatFocus {
	/**
	 * Switches a player's chat to a target, in place of the one they had. The player is told what they left and what
	 * they write to now.
	 *
	 * @param player the player, on this server
	 * @param target where what they write goes
	 */
	void enter(@NotNull SocialismusPlayer player, @NotNull FocusTarget target);

	/**
	 * Switches a player's chat back to the chats and tells them, or does nothing when it was not switched.
	 *
	 * @param player the player
	 */
	void leave(@NotNull SocialismusPlayer player);

	/**
	 * Returns where a player's chat is switched to.
	 *
	 * @param player the player
	 * @return the target, empty while they write in the chats
	 */
	@NotNull Optional<FocusTarget> current(@NotNull SocialismusPlayer player);

	/**
	 * Takes every player out of the targets of a module, such as when it stops, and tells them.
	 *
	 * @param module the module's id
	 */
	void close(@NotNull String module);
}
