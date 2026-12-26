package me.whereareiam.socialismus.module.warden.common.dictionary;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionary;
import me.whereareiam.socialismus.module.warden.api.exception.InvalidDictionaryException;
import me.whereareiam.socialismus.module.warden.api.model.dictionary.WrittenDictionary;
import me.whereareiam.socialismus.module.warden.api.model.dictionary.WrittenEntry;
import me.whereareiam.socialismus.writing.Writing;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * A dictionary with every entry compiled.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class DefaultDictionary implements Dictionary {
	private final List<Pattern> terms;
	private final List<Website> websites;
	private final List<Pattern> patterns;

	/**
	 * Compiles a dictionary.
	 *
	 * @param written the dictionary as its file has it
	 * @return the dictionary
	 * @throws InvalidDictionaryException when an entry cannot work
	 */
	public static @NotNull DefaultDictionary of(@NotNull WrittenDictionary written) {
		List<Pattern> terms = new ArrayList<>();
		List<Website> websites = new ArrayList<>();
		List<Pattern> patterns = new ArrayList<>();
		for (WrittenEntry entry : written.getEntries() == null ? List.<WrittenEntry>of() : written.getEntries()) {
			if (entry.getPattern() != null) {
				patterns.add(pattern(written.getId(), entry.getPattern()));
				continue;
			}
			if (entry.getText() == null || entry.getText().isBlank())
				throw new InvalidDictionaryException(written.getId(), "an entry needs a text or a pattern");

			terms.add(TermPattern.of(entry.getText(), entry.isPart(), written.isDisguised()));
			websites.add(Website.of(entry.getText()));
		}

		return new DefaultDictionary(terms, websites, patterns);
	}

	@Override
	public @NotNull List<Writing.Part> find(@NotNull String text) {
		List<Writing.Part> found = new ArrayList<>();
		terms.forEach(term -> find(term, text, found));
		patterns.forEach(pattern -> find(pattern, text, found));

		return found;
	}

	@Override
	public boolean lists(@NotNull String address) {
		Website website = Website.of(address);

		return websites.stream().anyMatch(listed -> listed.covers(website))
				|| patterns.stream().anyMatch(pattern -> pattern.matcher(address).matches());
	}

	private static void find(Pattern pattern, String text, List<Writing.Part> found) {
		Matcher matcher = pattern.matcher(text);
		while (matcher.find())
			if (matcher.end() > matcher.start()) found.add(new Writing.Part(matcher.start(), matcher.end()));
	}

	private static Pattern pattern(String dictionary, String written) {
		try {
			return Pattern.compile(written, TermPattern.FLAGS);
		} catch (PatternSyntaxException failure) {
			throw new InvalidDictionaryException(dictionary, "the pattern " + written + " has an error: " + failure.getDescription());
		}
	}
}
