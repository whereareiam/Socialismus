package me.whereareiam.socialismus.service.style;

import me.whereareiam.socialismus.exception.StyleException;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The styles of {@code styles.yml}, which decide what players may format in what they write. A place where players
 * write binds the styles it accepts once, with its path, the way it binds its conditions, and then asks it for the
 * style of each writer:
 *
 * <pre>{@code
 * StylePlace place = styles.place("bubbles.default.styles", bubble.getStyles());
 * Component content = place.of(sender).read(text);
 * }</pre>
 *
 * <p>A text is read once, on the server that hosts its writer, where their conditions can be checked, and travels to
 * other servers as it was read.</p>
 *
 * <p>Tags that act on whoever reads a message or make the server look something up ({@code click}, {@code insert},
 * {@code nbt}, {@code selector}, {@code score}, {@code newline}, {@code reset}) are never read, whatever a style
 * allows.</p>
 */
public interface Styles {
	/**
	 * Binds the styles a place accepts.
	 *
	 * @param path     where the list is, such as {@code chats.global.parameters.styles}, for the failure
	 * @param accepted the ids of the styles, from lowest to highest
	 * @return the place
	 * @throws StyleException naming the path of an id no style has, once the styles are bound; a place bound before
	 *                        then is checked when they are
	 */
	@NotNull StylePlace place(@NotNull String path, @NotNull List<String> accepted);
}
