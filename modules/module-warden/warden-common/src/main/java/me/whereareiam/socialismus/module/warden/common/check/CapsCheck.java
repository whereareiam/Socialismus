package me.whereareiam.socialismus.module.warden.common.check;

import me.whereareiam.socialismus.module.warden.api.check.Check;
import me.whereareiam.socialismus.module.warden.api.check.Detection;
import me.whereareiam.socialismus.module.warden.api.check.Detector;
import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionaries;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

/**
 * {@code caps: { percent: 70, minimumLength: 8 }}: finds texts written mostly in capitals. Censored, they are sent in
 * lower case.
 */
public final class CapsCheck implements Check<CapsCheck.Settings> {
	private static final Pattern SHOUTED = Pattern.compile("[\\p{L}\\p{M}\\p{N}]*\\p{Lu}[\\p{L}\\p{M}\\p{N}]*");

	@Override
	public @NotNull Class<Settings> settings() {
		return Settings.class;
	}

	@Override
	public boolean isCensoring() {
		return true;
	}

	@Override
	public @NotNull Detector prepare(@NotNull Settings settings, @NotNull Dictionaries dictionaries) {
		if (settings.percent() < 1 || settings.percent() > 100)
			throw new IllegalArgumentException("caps needs a percent from 1 to 100");

		return writing -> detect(writing.text(), settings);
	}

	private static Detection detect(String text, Settings settings) {
		long capitals = text.codePoints().filter(Character::isUpperCase).count();
		// Letters of scripts without capitals count for neither side.
		long letters = capitals + text.codePoints().filter(Character::isLowerCase).count();
		if (letters < Math.max(1, settings.minimumLength()) || capitals * 100 < letters * settings.percent()) return Detection.none();

		List<Detection.Part> parts = SHOUTED.matcher(text).results().map(CapsCheck::lowered).toList();

		return Detection.of(parts);
	}

	private static Detection.Part lowered(MatchResult word) {
		return new Detection.Part(word.start(), word.end(), word.group().toLowerCase(Locale.ROOT));
	}

	/**
	 * The check's settings.
	 *
	 * @param percent       how many of a hundred letters are capitals in a text that breaks the rule
	 * @param minimumLength how many letters a text has at least; any number when left out
	 */
	public record Settings(int percent, int minimumLength) {
	}
}
