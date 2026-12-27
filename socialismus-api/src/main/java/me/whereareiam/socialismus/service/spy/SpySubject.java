package me.whereareiam.socialismus.service.spy;

import me.whereareiam.semantica.Message;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * Something staff can watch, such as private messages, added with {@link Spying#add}.
 */
public interface SpySubject {
	/**
	 * Returns the subject's id, the word staff write in {@code /socialspy}.
	 *
	 * @return the id in lower case, such as {@code messages}
	 */
	@NotNull String id();

	/**
	 * Returns what the texts of {@code /socialspy} call the subject.
	 *
	 * @return the name, such as "private messages"
	 */
	@NotNull Message name();

	/**
	 * Returns the subject's settings as they are now.
	 *
	 * @return the settings
	 */
	@NotNull SpySettings settings();

	/**
	 * Returns the path of the settings, which a list that cannot be bound is named by.
	 *
	 * @return the path, such as {@code spy}
	 */
	default @NotNull String path() {
		return "spy";
	}

	/**
	 * Returns the parts of the subject staff can watch alone, to complete the command.
	 *
	 * @return the parts, such as the names of rooms
	 */
	@NotNull Collection<String> details();

	/**
	 * Returns whether staff can watch a part of the subject alone.
	 *
	 * @param detail the part as staff wrote it
	 * @return whether there is one, by default when it is among the {@link #details()}
	 */
	default boolean knows(@NotNull String detail) {
		return details().stream().anyMatch(detail::equalsIgnoreCase);
	}
}
