package me.whereareiam.socialismus.writing;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads a content as the text its writer wrote and changes parts of it by their place in that text, keeping the style
 * around each part. A part may run through several components, as a word does whose letters differ in colour.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ContentEdits {
	/**
	 * Returns the text of a content, component after component.
	 *
	 * @param content the content
	 * @return its text
	 */
	public static @NotNull String plain(@NotNull Component content) {
		StringBuilder text = new StringBuilder();
		append(content, text);

		return text.toString();
	}

	/**
	 * Returns whether a part of a content is text through and through, so it can be changed. What a client words
	 * itself, such as the name of an item in the reader's language, cannot.
	 *
	 * @param content the content
	 * @param start   where the part starts in the text
	 * @param end     where it ends, exclusive
	 * @return whether it can be changed
	 */
	public static boolean changeable(@NotNull Component content, int start, int end) {
		List<int[]> spans = new ArrayList<>();
		spans(content, new int[]{0}, spans);

		int covered = spans.stream().mapToInt(span -> Math.max(0, Math.min(end, span[1]) - Math.max(start, span[0]))).sum();

		return start < end && covered == end - start;
	}

	/**
	 * Changes parts of a content; what takes the place of a part gets the style where the part started.
	 *
	 * @param content the content
	 * @param edits   the changes, in the order of the text, none overlapping another and each changeable
	 * @return the changed content
	 */
	public static @NotNull Component apply(@NotNull Component content, @NotNull List<Edit> edits) {
		if (edits.isEmpty()) return content;

		return rebuild(content, new int[]{0}, edits);
	}

	private static void append(Component node, StringBuilder text) {
		text.append(own(node));
		node.children().forEach(child -> append(child, text));
	}

	private static void spans(Component node, int[] offset, List<int[]> spans) {
		String own = own(node);
		if (node instanceof TextComponent) spans.add(new int[]{offset[0], offset[0] + own.length()});
		offset[0] += own.length();
		node.children().forEach(child -> spans(child, offset, spans));
	}

	private static Component rebuild(Component node, int[] offset, List<Edit> edits) {
		int start = offset[0];
		String own = own(node);
		offset[0] += own.length();

		List<Component> children = new ArrayList<>();
		for (Component child : node.children()) children.add(rebuild(child, offset, edits));
		if (!(node instanceof TextComponent text)) return node.children(children);

		int end = start + own.length();
		List<Edit> inside = edits.stream()
				.filter(edit -> edit.start() < end && start < edit.end())
				.toList();
		if (inside.isEmpty()) return node.children(children);

		List<Component> pieces = new ArrayList<>();
		int cursor = 0;
		for (Edit edit : inside) {
			int at = Math.max(edit.start(), start) - start;
			if (at > cursor) pieces.add(Component.text(own.substring(cursor, at)));
			if (edit.start() >= start && edit.replacement() != null) pieces.add(edit.replacement());
			cursor = Math.min(edit.end(), end) - start;
		}
		if (cursor < own.length()) pieces.add(Component.text(own.substring(cursor)));
		pieces.addAll(children);

		return text.content("").children(pieces);
	}

	// A component's own text, without its children's.
	private static String own(Component node) {
		if (node instanceof TextComponent text) return text.content();

		return PlainTextComponentSerializer.plainText().serialize(node.children(List.of()));
	}

	/**
	 * A part of the text and what takes its place.
	 *
	 * @param start       where it starts in the text
	 * @param end         where it ends, exclusive
	 * @param replacement what takes its place, {@code null} to remove it
	 * @param kept        whether later handlers leave the replacement as it is, such as a tag with its own colours
	 */
	public record Edit(int start, int end, @Nullable Component replacement, boolean kept) {
		/**
		 * Makes a change whose replacement later handlers may change.
		 *
		 * @param start       where the part starts in the text
		 * @param end         where it ends, exclusive
		 * @param replacement what takes its place, {@code null} to remove it
		 */
		public Edit(int start, int end, @Nullable Component replacement) {
			this(start, end, replacement, false);
		}

		/**
		 * Returns how long the text of the replacement is.
		 *
		 * @return the length, 0 when the part is removed
		 */
		public int length() {
			return replacement == null ? 0 : plain(replacement).length();
		}
	}
}
