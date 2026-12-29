package me.whereareiam.socialismus.service.text;

import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.Recipient;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.List;

/**
 * Socialismus's texts: the messenger that words them in each reader's language, and the texts of each module. Core's
 * texts are the files of {@code languages/<language>/}, a module's the files {@code modules/<id>/languages/<language>.yml};
 * the defaults each declares with Semantica's {@code @Messages} lie below them.
 *
 * <pre>{@code
 * TextSource texts = textService.add("chirper", ChirperMessages.class, context.dataFolder());   // in enable
 * player.send(messages.vote(player.getUsername()));
 * texts.close();                                                                              // in disable
 * }</pre>
 * A text for one player or the console goes through its {@link SocialismusSender#send(me.whereareiam.semantica.Message)};
 * the messenger serves what goes to several readers at once, such as an announcement.
 */
public interface TextService {
	/**
	 * The messenger. It stays the same across reloads and follows the language settings as they are now.
	 *
	 * @return the messenger
	 */
	@NotNull Messenger<SocialismusSender, Component> messenger();

	/**
	 * Adds an owner's texts: the defaults its jar declares, below the files of {@code languages/} in its folder, and
	 * its display file, {@code display.yml} in its folder. Adding texts for an owner that has some replaces them.
	 *
	 * @param owner  the owner, such as a module's id
	 * @param anchor a class of the owner's jar, whose declared defaults are read
	 * @param folder the owner's folder, such as {@code modules/chirper}
	 * @return the added texts, closed when the owner stops
	 */
	@NotNull TextSource add(@NotNull String owner, @NotNull Class<?> anchor, @NotNull Path folder);

	/**
	 * Tells whether a key has a text that says something, in the fallback language or the one of every language. An
	 * admin who blanks a text leaves its place to the next key, such as a chat's denied text to Socialismus's own.
	 *
	 * @param key the key, such as {@code socialismus.chat.denied.world.outside}
	 * @return {@code true} when a text exists and is not blank
	 */
	boolean has(@NotNull String key);

	/**
	 * Checks a text an admin wrote, such as a chat format, so a config entry with a mistyped reference or a syntax
	 * error is skipped with a warning instead of reaching players.
	 *
	 * @param content the text
	 * @return what is wrong with it, empty when nothing is
	 */
	@NotNull List<String> check(@NotNull Content content);

	/**
	 * Words the chat of a display for a sender without showing it, for a component Socialismus puts together itself.
	 *
	 * @param sender  who reads it
	 * @param display the display
	 * @return the component
	 * @see Messenger#word(Recipient, Display)
	 */
	default @NotNull Component word(@NotNull SocialismusSender sender, @NotNull Display display) {
		Messenger<SocialismusSender, Component> messenger = messenger();
		return messenger.word(messenger.recipient(sender), display);
	}

	/**
	 * Words a text without its styles and without a reader, in the language of players whose own has no texts, for what
	 * takes plain words only, such as the server's own list of commands.
	 *
	 * @param message the text
	 * @return its words
	 */
	@NotNull String plain(@NotNull Message message);

	/**
	 * Returns how the messenger sees a sender, such as to send a display about it.
	 *
	 * @param sender the sender
	 * @return its recipient
	 */
	default @NotNull Recipient recipient(@NotNull SocialismusSender sender) {
		return messenger().recipient(sender);
	}

	/**
	 * Turns a component Socialismus put together into a value a display shows, such as a chat message.
	 *
	 * @param component the component
	 * @return the value
	 * @see Messenger#value(Object)
	 */
	default @NotNull Value value(@NotNull Component component) {
		return messenger().value(component);
	}

	/**
	 * Texts an owner added; closing them takes them away.
	 */
	interface TextSource extends AutoCloseable {
		/**
		 * Takes the texts away.
		 */
		@Override
		void close();
	}
}
