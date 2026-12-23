package me.whereareiam.socialismus.module.bubbler.common.worker.container;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.flattener.FlattenerListener;
import net.kyori.adventure.text.format.Style;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Breaks a text into the lines of a bubble. The width counts the characters a player sees, whatever their colours, and
 * every character keeps its style.
 */
final class LineBreaker {
	private final int width;
	private final String separator;

	private final List<Component> lines = new ArrayList<>();
	private List<Glyph> line = new ArrayList<>();

	private LineBreaker(int width, String separator) {
		this.width = width;
		this.separator = separator;
	}

	/**
	 * Breaks a text between words, and a word that is wider than a line within it.
	 *
	 * @param text      the text
	 * @param width     how many characters a line holds
	 * @param separator what a line ends with where a word is broken
	 * @return the lines, from the first to the last
	 */
	static @NotNull List<Component> lines(@NotNull Component text, int width, @NotNull String separator) {
		LineBreaker breaker = new LineBreaker(width, separator);
		words(glyphs(text)).forEach(breaker::add);
		if (!breaker.line.isEmpty()) breaker.end();

		return breaker.lines;
	}

	private void add(List<Glyph> word) {
		// The space after a word takes no width of its own line, so a word fits without it.
		List<Glyph> rest = word;
		if (line.size() + visible(rest) > width) {
			if (visible(rest) <= width) end();
			while (visible(rest) > width) {
				if (line.size() >= width) end();
				int taken = width - line.size();
				line.addAll(rest.subList(0, taken));
				Style style = line.getLast().style();
				separator.codePoints().forEach(character -> line.add(new Glyph(character, style)));
				end();
				rest = rest.subList(taken, rest.size());
			}
		}
		line.addAll(rest);
	}

	private void end() {
		int from = 0;
		int to = line.size();
		while (from < to && line.get(from).isSpace()) from++;
		while (to > from && line.get(to - 1).isSpace()) to--;

		lines.add(text(line.subList(from, to)));
		line = new ArrayList<>();
	}

	private static int visible(List<Glyph> word) {
		return !word.isEmpty() && word.getLast().isSpace() ? word.size() - 1 : word.size();
	}

	// The words with the space that follows each.
	private static List<List<Glyph>> words(List<Glyph> glyphs) {
		List<List<Glyph>> words = new ArrayList<>();
		int start = 0;
		for (int i = 0; i < glyphs.size(); i++) {
			if (!glyphs.get(i).isSpace()) continue;

			words.add(glyphs.subList(start, i + 1));
			start = i + 1;
		}
		if (start < glyphs.size()) words.add(glyphs.subList(start, glyphs.size()));

		return words;
	}

	private static List<Glyph> glyphs(Component text) {
		List<Glyph> glyphs = new ArrayList<>();
		Deque<Style> styles = new ArrayDeque<>(List.of(Style.empty()));
		ComponentFlattener.basic().flatten(text, new FlattenerListener() {
			@Override
			public void pushStyle(@NotNull Style style) {
				styles.push(styles.element().merge(style));
			}

			@Override
			public void component(@NotNull String content) {
				content.codePoints().forEach(character -> glyphs.add(new Glyph(character, styles.element())));
			}

			@Override
			public void popStyle(@NotNull Style style) {
				styles.pop();
			}
		});

		return glyphs;
	}

	private static Component text(List<Glyph> glyphs) {
		TextComponent.Builder text = Component.text();
		int start = 0;
		for (int i = 1; i <= glyphs.size(); i++) {
			Style style = glyphs.get(start).style();
			if (i < glyphs.size() && glyphs.get(i).style().equals(style)) continue;

			StringBuilder run = new StringBuilder();
			glyphs.subList(start, i).forEach(glyph -> run.appendCodePoint(glyph.character()));
			text.append(Component.text(run.toString(), style));
			start = i;
		}

		return text.build();
	}

	private record Glyph(int character, Style style) {
		private boolean isSpace() {
			return character == ' ';
		}
	}
}
