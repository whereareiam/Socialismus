package me.whereareiam.socialismus.writing;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * The way every text a player writes takes before it is sent. Whoever takes text from players, such as chat or a
 * module with private messages, hands it in; whoever checks or changes text adds a handler. Neither knows the other,
 * so a new place works with every handler and a new handler in every place.
 *
 * <pre>{@code
 * // where players write, once its style is read, on the server that hosts the writer
 * if (writings.process(Message.PLACE, message).isRefused()) return;
 * deliver(message);
 * message.recordings().record();
 *
 * // where text is checked or changed
 * writings.add(new Quiet());
 * }</pre>
 *
 * <p>A text goes this way once: neither a copy that reaches another server nor what is made of a sent text, such as
 * the bubble of a chat message, is handed in again.
 */
public interface Writings {
	/**
	 * Adds a place, so handlers know its name before anyone writes there.
	 *
	 * @param place the place
	 */
	void addPlace(@NotNull WritingPlace<?> place);

	/**
	 * Removes a place, such as when its module stops.
	 *
	 * @param place the place
	 */
	void removePlace(@NotNull WritingPlace<?> place);

	/**
	 * Returns the places players can write in now.
	 *
	 * @return the places
	 */
	@NotNull Collection<WritingPlace<?>> places();

	/**
	 * Adds a handler.
	 *
	 * @param handler the handler
	 */
	void add(@NotNull WritingHandler handler);

	/**
	 * Removes a handler, such as when its module stops.
	 *
	 * @param handler the handler
	 */
	void remove(@NotNull WritingHandler handler);

	/**
	 * Takes a text through every step. Its content holds the changes afterwards; a refused text must not be sent, and
	 * its writer was already told why.
	 *
	 * @param place   where the text was written
	 * @param written what holds the text
	 * @param <T>     what holds the text there
	 * @return the text as the handlers left it
	 */
	<T extends Written> @NotNull Writing process(@NotNull WritingPlace<T> place, @NotNull T written);
}
