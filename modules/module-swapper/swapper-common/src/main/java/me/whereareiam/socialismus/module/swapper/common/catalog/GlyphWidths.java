package me.whereareiam.socialismus.module.swapper.common.catalog;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.flattener.FlattenerListener;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Knows how wide a text is in a player's chat, in the game's pixels, as the game's own font draws it. How wide the
 * characters of another font are only the resource pack knows that brings it.
 */
final class GlyphWidths {
	private static final String TABLE = "glyph-widths.txt";
	private static final Key GAME_FONT = Key.key("minecraft", "default");

	// What Unifont draws: letters of half its cell, and those of East Asia and emojis of the whole.
	private static final int NARROW = 5;
	private static final int WIDE = 9;
	private static final int FIRST_WIDE = 0x1100;

	private static final Map<Integer, Integer> WIDTHS = read();

	private GlyphWidths() {
	}

	/**
	 * Measures a text of one line.
	 *
	 * @param text       the text
	 * @param otherFonts how wide each character is that a font other than the game's draws
	 * @return the width
	 */
	static int of(@NotNull Component text, int otherFonts) {
		Measuring measuring = new Measuring(otherFonts);
		ComponentFlattener.basic().flatten(text, measuring);

		return measuring.width;
	}

	private static int glyph(int character) {
		Integer known = WIDTHS.get(character);
		if (known != null) return known;

		return character < FIRST_WIDE ? NARROW : WIDE;
	}

	private static Map<Integer, Integer> read() {
		Map<Integer, Integer> widths = new HashMap<>();
		try (InputStream table = GlyphWidths.class.getResourceAsStream(TABLE)) {
			if (table == null) throw new IllegalStateException("Swapper's jar holds no " + TABLE);

			new BufferedReader(new InputStreamReader(table, StandardCharsets.UTF_8)).lines()
					.filter(line -> !line.startsWith("#"))
					.forEach(line -> add(line, widths));
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}

		return Map.copyOf(widths);
	}

	// A line such as "4: 20 49 66-68": a width, then its characters and runs of them.
	private static void add(String line, Map<Integer, Integer> widths) {
		int colon = line.indexOf(':');
		int width = Integer.parseInt(line.substring(0, colon));
		for (String run : line.substring(colon + 1).trim().split(" ")) {
			String[] ends = run.split("-");
			int last = Integer.parseInt(ends[ends.length - 1], 16);
			for (int character = Integer.parseInt(ends[0], 16); character <= last; character++) widths.put(character, width);
		}
	}

	/**
	 * Adds up the characters of a text, each in the style that reaches it.
	 */
	private static final class Measuring implements FlattenerListener {
		private final int otherFonts;
		private final Deque<Style> styles = new ArrayDeque<>();
		private int width;

		private Measuring(int otherFonts) {
			this.otherFonts = otherFonts;
			styles.push(Style.empty());
		}

		@Override
		public void pushStyle(@NotNull Style style) {
			styles.push(style.merge(styles.element(), Style.Merge.Strategy.IF_ABSENT_ON_TARGET));
		}

		@Override
		public void component(@NotNull String text) {
			Style style = styles.element();
			boolean game = style.font() == null || GAME_FONT.equals(style.font());
			int bold = style.hasDecoration(TextDecoration.BOLD) ? 1 : 0;
			text.codePoints().forEach(character -> width += (game ? glyph(character) : otherFonts) + bold);
		}

		@Override
		public void popStyle(@NotNull Style style) {
			styles.pop();
		}
	}
}
