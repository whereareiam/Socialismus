package me.whereareiam.socialismus.module.warden.common.dictionary;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Turns a word or phrase of a dictionary into the pattern that finds it, whole or inside other words, and in the
 * disguises players give it: other characters that look alike, stretched letters, and signs or spaces between them.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class TermPattern {
	static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;

	private static final String LETTER = "[\\p{L}\\p{N}]";
	private static final String BETWEEN_WORDS = "[^\\p{L}\\p{N}]+";
	private static final String SIGNS = "[^\\p{L}\\p{N}\\s]{0,3}";
	/**
	 * What stands for a letter: digits and signs, its accented forms, and Cyrillic letters of the same shape.
	 */
	private static final Map<Integer, String> LOOKALIKES = Map.ofEntries(
			alike('a', "4@àáâãäåāа"),
			alike('b', "8в"),
			alike('c', "çćčс"),
			alike('e', "3€èéêëēěе"),
			alike('g', "9ğ"),
			alike('h', "н"),
			alike('i', "1!|ìíîïīі"),
			alike('k', "к"),
			alike('l', "1|"),
			alike('m', "м"),
			alike('n', "ñńň"),
			alike('o', "0òóôõöøōо"),
			alike('p', "р"),
			alike('s', "5$śšѕ"),
			alike('t', "7+т"),
			alike('u', "ùúûüūů"),
			alike('x', "х"),
			alike('y', "ýÿу"),
			alike('z', "2źžż")
	);

	/**
	 * Makes the pattern of a term.
	 *
	 * @param term      the word or phrase
	 * @param part      whether it is also found inside other words
	 * @param disguised whether it is also found in disguise
	 * @return the pattern
	 */
	static @NotNull Pattern of(@NotNull String term, boolean part, boolean disguised) {
		String stripped = term.strip();
		String body = Arrays.stream(stripped.split("\\s+"))
				.map(word -> disguised ? disguised(word) : Pattern.quote(word))
				.collect(Collectors.joining(BETWEEN_WORDS));
		if (part) return Pattern.compile(body, FLAGS);

		// A term that ends in a sign, such as c++, has no word to end there.
		String before = Character.isLetterOrDigit(stripped.codePointAt(0)) ? "(?<!" + LETTER + ")" : "";
		String after = Character.isLetterOrDigit(stripped.codePointBefore(stripped.length())) ? "(?!" + LETTER + ")" : "";

		return Pattern.compile(before + "(?:" + body + ")" + after, FLAGS);
	}

	// Spaces count only where they stand between all letters, so "has set" holds no word of its last and first ones.
	private static String disguised(String word) {
		String[] letters = word.codePoints().mapToObj(TermPattern::letter).toArray(String[]::new);

		return "(?:" + String.join(SIGNS, letters) + "|" + String.join("\\s+", letters) + ")";
	}

	private static String letter(int letter) {
		String alike = LOOKALIKES.get(Character.toLowerCase(letter));
		String written = Pattern.quote(Character.toString(letter));
		if (alike == null) return Character.isLetterOrDigit(letter) ? written + "+" : written;

		return "[" + written + Pattern.quote(alike) + "]+";
	}

	private static Map.Entry<Integer, String> alike(char letter, String characters) {
		return Map.entry((int) letter, characters);
	}
}
