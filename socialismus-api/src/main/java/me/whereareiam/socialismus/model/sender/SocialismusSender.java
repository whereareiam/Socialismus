package me.whereareiam.socialismus.model.sender;

import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Message;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Whoever runs Socialismus's commands and receives its texts: a player, or the console. Commands take it as their
 * sender, and it shows each text in its own language.
 *
 * <pre>{@code
 * @Command("socialismus reload")
 * public void reload(SocialismusSender sender) {
 *     sender.send(messages.reload().done(millis));
 * }
 * }</pre>
 */
public interface SocialismusSender {
	/**
	 * The sender's unique id.
	 *
	 * @return a player's unique id, or {@link SocialismusConsole#CONSOLE_ID} for the console
	 */
	@NotNull UUID getUniqueId();

	/**
	 * The sender's name.
	 *
	 * @return a player's name, or {@code CONSOLE}
	 */
	@NotNull String getUsername();

	/**
	 * Shows a text in the sender's language.
	 *
	 * @param message the text, such as one of a {@code @Messages} interface
	 */
	void send(@NotNull Message message);

	/**
	 * Shows a display in the sender's language: its chat, title, action bar, boss bar and sound parts that reach it.
	 *
	 * @param display the display
	 */
	void send(@NotNull Display display);

	/**
	 * Shows a component that is already put together, such as a chat line rendered for this sender.
	 *
	 * @param message the component
	 */
	void sendMessage(@NotNull Component message);

	/**
	 * Tells whether the sender has a permission.
	 *
	 * @param permission the permission
	 * @return {@code true} when it has it; the console has every permission
	 */
	boolean hasPermission(@NotNull String permission);

	/**
	 * The language the sender's client reports.
	 *
	 * @return the language, or empty for the console and a client that reports none
	 */
	@NotNull Optional<Locale> getLanguage();

	/**
	 * The audience the sender's texts are shown to.
	 *
	 * @return the audience
	 */
	@NotNull Audience getAudience();

	/**
	 * Tells whether the sender is the server's console, whose texts are written to the log.
	 *
	 * @return {@code true} for the console
	 */
	default boolean isConsole() {
		return false;
	}
}
