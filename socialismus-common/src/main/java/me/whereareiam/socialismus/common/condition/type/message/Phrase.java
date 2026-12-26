package me.whereareiam.socialismus.common.condition.type.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * An entry of {@code content: { words: [...] }}, such as {@code how claim*|protect* land}: the words a message holds,
 * in any order. {@code |} separates words one of which is enough, and a {@code *} at a word's end takes any ending.
 * Words are compared whole, ignoring case, punctuation and apostrophes, so {@code whats} also fits {@code What's}.
 */
public final class Phrase {
	private static final Pattern APOSTROPHES = Pattern.compile("['’`]");
	private static final Pattern SEPARATORS = Pattern.compile("[^\\p{L}\\p{M}\\p{N}_]+");
	private static final Pattern SPACES = Pattern.compile("\\s+");

	private final String written;
	private final List<List<Word>> words;

	/**
	 * Reads an entry as an admin wrote it.
	 *
	 * @param written the entry
	 * @throws IllegalArgumentException when it names no word, or a {@code |} or {@code *} stands without one
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public Phrase(@NotNull String written) {
		if (written.isBlank()) throw new IllegalArgumentException("an entry of words names at least one word");

		this.written = written;
		this.words = SPACES.splitAsStream(written.strip()).map(this::alternatives).toList();
	}

	/**
	 * Splits a text into the words phrases are compared with.
	 *
	 * @param text the text, such as a message
	 * @return its words in lower case, in order
	 */
	public static @NotNull List<String> words(@NotNull String text) {
		String joined = APOSTROPHES.matcher(text).replaceAll("").toLowerCase(Locale.ROOT);

		return SEPARATORS.splitAsStream(joined).filter(word -> !word.isEmpty()).toList();
	}

	/**
	 * Checks whether a message holds every word of the entry.
	 *
	 * @param message the message's words, as {@link #words(String)} splits them
	 * @return whether it does
	 */
	public boolean fits(@NotNull List<String> message) {
		return words.stream().allMatch(alternatives -> alternatives.stream().anyMatch(word -> word.fits(message)));
	}

	@Override
	public String toString() {
		return written;
	}

	private List<Word> alternatives(String token) {
		return Arrays.stream(token.split("\\|", -1)).map(this::word).toList();
	}

	private Word word(String alternative) {
		boolean anyEnding = alternative.endsWith("*");
		List<String> parts = words(alternative);
		if (parts.isEmpty())
			throw new IllegalArgumentException("a | or * stands without a word in \"" + written + "\"");

		return new Word(parts, anyEnding);
	}

	/**
	 * A word of the entry. One written with a separator inside, such as {@code e-mail}, is several words of a message
	 * in a row.
	 */
	private record Word(List<String> parts, boolean anyEnding) {
		private boolean fits(List<String> message) {
			for (int start = 0; start + parts.size() <= message.size(); start++)
				if (fitsAt(message, start)) return true;

			return false;
		}

		private boolean fitsAt(List<String> message, int start) {
			int last = parts.size() - 1;
			if (!message.subList(start, start + last).equals(parts.subList(0, last))) return false;

			String word = message.get(start + last);
			String part = parts.get(last);

			return anyEnding ? word.startsWith(part) : word.equals(part);
		}
	}
}
