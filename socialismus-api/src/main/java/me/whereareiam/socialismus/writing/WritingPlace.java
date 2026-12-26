package me.whereareiam.socialismus.writing;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

/**
 * Names a place where players write, such as chat. A module that takes text from players names its place after its
 * id, the way it names its conditions, and holds it where the text is:
 *
 * <pre>{@code
 * public static final WritingPlace<Message> PLACE = WritingPlace.of("dialogue:private", Message.class).confidential();
 * }</pre>
 *
 * @param <T> what holds the text there
 */
@Getter
@ToString
@EqualsAndHashCode(of = "name")
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class WritingPlace<T extends Written> {
	private static final Pattern NAME = Pattern.compile("([a-z0-9-]+:)?[a-z0-9-]+");

	/**
	 * The place's name: {@code chat} for Socialismus's own, {@code <module id>:<name>} for a module's.
	 */
	private final @NotNull String name;

	/**
	 * What holds the text there.
	 */
	private final @NotNull Class<T> type;

	/**
	 * Whether what is written there is meant only for those it is sent to, such as a private message, so nobody else
	 * is shown it, the staff included.
	 */
	private final boolean confidential;

	/**
	 * Names a place.
	 *
	 * @param name the module's id and the place, such as {@code dialogue:private}
	 * @param type what holds the text there
	 * @param <T>  what holds the text there
	 * @return the place
	 * @throws IllegalArgumentException when the name is not in lower case
	 */
	public static <T extends Written> @NotNull WritingPlace<T> of(@NotNull String name, @NotNull Class<T> type) {
		if (!NAME.matcher(name).matches())
			throw new IllegalArgumentException("A place's name is its module and the place in lower case, such as dialogue:private, not " + name);

		return new WritingPlace<>(name, type, false);
	}

	/**
	 * Returns the place as a {@linkplain #isConfidential() confidential} one.
	 *
	 * @return the place
	 */
	public @NotNull WritingPlace<T> confidential() {
		return new WritingPlace<>(name, type, true);
	}
}
