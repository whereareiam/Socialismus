package me.whereareiam.socialismus.service.spy;

import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/**
 * Staff reading what others write that does not reach them, such as private messages. Each feature adds a
 * {@link SpySubject}, asks who watches it, and shows them the text itself. Staff choose what they watch with
 * {@code /socialspy}; it is remembered and holds on every server of a network.
 *
 * <pre>{@code
 * spying.add(new LetterSubject());                                              // when the module starts
 *
 * if (!spying.hides("letters", author))
 *     for (SocialismusPlayer staff : spying.watching("letters", List.of(author.getUsername())))
 *         staff.send(messages.copy(letter));
 *
 * spying.notify("letters", author, messages.staffCanRead());
 * spying.remove("letters");                                                     // when it stops
 * }</pre>
 */
public interface Spying {
	/**
	 * Adds a subject, in place of one with the same id, and binds the conditions of its settings, again after every
	 * reload.
	 *
	 * @param subject the subject
	 * @throws me.whereareiam.conditia.exception.ConditionException when a list of its settings cannot be bound; it
	 *                                                              names the path
	 */
	void add(@NotNull SpySubject subject);

	/**
	 * Removes a subject. What staff watch of it is kept until it is added again.
	 *
	 * @param id the subject's id
	 */
	void remove(@NotNull String id);

	/**
	 * Returns whether a player's texts are never shown to staff: the subject is off or unknown, or the player meets its
	 * {@code exempt}. Ask on the server the player is on, the only one that can check them.
	 *
	 * @param subject the subject's id
	 * @param player  the player
	 * @return whether nobody may be shown them
	 */
	boolean hides(@NotNull String subject, @NotNull SocialismusPlayer player);

	/**
	 * Returns the staff on this server who watch a subject and still meet its {@code requires}.
	 *
	 * @param subject the subject's id
	 * @param details what the text belongs to, such as the room it is written in; who watches only some of the subject
	 *                is returned when one of theirs is among them
	 * @return the staff, also those the text reached anyway
	 */
	@NotNull Collection<SocialismusPlayer> watching(@NotNull String subject, @NotNull Collection<String> details);

	/**
	 * Tells a player that staff can read what they write, as often as the subject's {@code notice} says, and not when
	 * nobody can.
	 *
	 * @param subject the subject's id
	 * @param player  the player
	 * @param notice  what they are told
	 */
	void notify(@NotNull String subject, @NotNull SocialismusPlayer player, @NotNull Message notice);

	/**
	 * Makes a player watch, or stop, and tells them the outcome or why there is none. Without a subject it is
	 * everything they may watch.
	 *
	 * @param player  the player
	 * @param subject the subject's id
	 * @param detail  the only part of the subject to watch, {@code null} for all of it
	 */
	void toggle(@NotNull SocialismusPlayer player, @Nullable String subject, @Nullable String detail);

	/**
	 * Returns the subjects a player may watch.
	 *
	 * @param player the player
	 * @return the subjects, in the order of their ids
	 */
	@NotNull Collection<SpySubject> open(@NotNull SocialismusPlayer player);
}
