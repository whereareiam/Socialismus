package me.whereareiam.socialismus.module.colorizer.common.colouring;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.writing.ContentEdits;
import me.whereareiam.socialismus.writing.Writing;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Colours one content letter by letter. What has a colour of its own keeps it, and so does what a handler before
 * keeps; the gradient runs on underneath, so what follows has the colour of its place.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Colouring {
	private final Gradient gradient;
	private final List<Writing.Part> kept;
	// How many letters the content has; one outside the basic plane, such as an emoji, takes two chars.
	private final int letters;
	private int offset;
	private int letter;

	/**
	 * Colours a content.
	 *
	 * @param content  the content
	 * @param gradient the colours
	 * @param kept     the parts left as they are, by their place in the content's text
	 * @return the coloured content, which says the same
	 */
	public static @NotNull Component colour(@NotNull Component content, @NotNull Gradient gradient, @NotNull List<Writing.Part> kept) {
		String text = ContentEdits.plain(content);

		return new Colouring(gradient, kept, text.codePointCount(0, text.length())).colour(content, false);
	}

	private Component colour(Component node, boolean coloured) {
		boolean own = coloured || node.color() != null;
		Component alone = node.children(List.of());
		Component painted = paint(alone, ContentEdits.plain(alone), own);

		List<Component> children = new ArrayList<>(painted.children());
		for (Component child : node.children()) children.add(colour(child, own));

		return painted.children(children);
	}

	private Component paint(Component alone, String text, boolean coloured) {
		if (coloured || text.isEmpty()) {
			pass(text);
			return alone;
		}
		// What the client words itself has one colour, as its letters are only known there.
		if (!(alone instanceof TextComponent component)) return paintWhole(alone, text);

		List<Run> runs = runs(text);
		if (runs.size() == 1) return alone.color(runs.getFirst().colour());

		List<Component> pieces = new ArrayList<>();
		for (Run run : runs) pieces.add(Component.text(run.text(), run.colour()));

		return component.content("").children(pieces);
	}

	private Component paintWhole(Component alone, String text) {
		TextColor colour = colourHere();
		pass(text);

		return alone.color(colour);
	}

	// The letters of a text that follow each other in the same colour.
	private List<Run> runs(String text) {
		List<Run> runs = new ArrayList<>();
		StringBuilder same = new StringBuilder();
		TextColor last = null;
		for (int codePoint : text.codePoints().toArray()) {
			TextColor colour = colourHere();
			if (!same.isEmpty() && !Objects.equals(colour, last)) {
				runs.add(new Run(same.toString(), last));
				same.setLength(0);
			}
			same.appendCodePoint(codePoint);
			last = colour;
			letter++;
			offset += Character.charCount(codePoint);
		}
		runs.add(new Run(same.toString(), last));

		return runs;
	}

	// None where a handler before keeps what stands there.
	private @Nullable TextColor colourHere() {
		if (kept.stream().anyMatch(part -> part.overlaps(offset, offset + 1))) return null;

		return gradient.at(letter, letters);
	}

	private void pass(String text) {
		offset += text.length();
		letter += text.codePointCount(0, text.length());
	}

	private record Run(String text, @Nullable TextColor colour) {
	}
}
