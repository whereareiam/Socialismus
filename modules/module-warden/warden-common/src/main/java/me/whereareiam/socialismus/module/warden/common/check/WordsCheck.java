package me.whereareiam.socialismus.module.warden.common.check;

import me.whereareiam.socialismus.module.warden.api.check.Check;
import me.whereareiam.socialismus.module.warden.api.check.Detection;
import me.whereareiam.socialismus.module.warden.api.check.Detector;
import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionaries;
import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionary;
import me.whereareiam.socialismus.writing.Writing;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * {@code words: { in: [insults], except: [harmless] }}: finds the entries of dictionaries. What stands inside an entry
 * of an {@code except} dictionary is left alone, such as a word that only holds an insult.
 */
public final class WordsCheck implements Check<WordsCheck.Settings> {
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
		if (settings.in() == null || settings.in().isEmpty())
			throw new IllegalArgumentException("words names the dictionaries to look for, such as in: [insults]");

		List<Dictionary> forbidden = settings.in().stream().map(dictionaries::get).toList();
		List<Dictionary> harmless = settings.except() == null ? List.of() : settings.except().stream().map(dictionaries::get).toList();

		return writing -> detect(writing.text(), forbidden, harmless);
	}

	private static Detection detect(String text, List<Dictionary> forbidden, List<Dictionary> harmless) {
		List<Writing.Part> found = find(text, forbidden);
		if (found.isEmpty()) return Detection.none();

		List<Writing.Part> allowed = find(text, harmless);

		return Detection.of(found.stream()
				.filter(part -> allowed.stream().noneMatch(whole -> whole.start() <= part.start() && part.end() <= whole.end()))
				.map(part -> new Detection.Part(part.start(), part.end()))
				.toList());
	}

	private static List<Writing.Part> find(String text, List<Dictionary> dictionaries) {
		return dictionaries.stream().flatMap(dictionary -> dictionary.find(text).stream()).toList();
	}

	/**
	 * The check's settings.
	 *
	 * @param in     the ids of the dictionaries whose entries break the rule
	 * @param except the ids of dictionaries whose entries are harmless; none when left out
	 */
	public record Settings(@Nullable List<String> in, @Nullable List<String> except) {
	}
}
