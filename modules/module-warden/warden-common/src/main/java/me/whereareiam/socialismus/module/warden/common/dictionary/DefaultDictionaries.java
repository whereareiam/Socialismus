package me.whereareiam.socialismus.module.warden.common.dictionary;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionaries;
import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionary;
import me.whereareiam.socialismus.module.warden.api.exception.InvalidDictionaryException;
import me.whereareiam.socialismus.module.warden.api.model.dictionary.WrittenDictionary;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One generation of the dictionaries, as their files were when they were read.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class DefaultDictionaries implements Dictionaries {
	private final Map<String, Dictionary> dictionaries;

	/**
	 * Compiles the dictionaries.
	 *
	 * @param written the dictionaries of every file
	 * @return the dictionaries
	 * @throws InvalidDictionaryException when one cannot work
	 */
	public static @NotNull DefaultDictionaries of(@NotNull List<WrittenDictionary> written) {
		Map<String, Dictionary> dictionaries = new HashMap<>();
		for (WrittenDictionary dictionary : written) {
			if (dictionary.getId() == null || dictionary.getId().isBlank())
				throw new InvalidDictionaryException("?", "a dictionary needs an id");
			if (dictionaries.put(dictionary.getId(), DefaultDictionary.of(dictionary)) != null)
				throw new InvalidDictionaryException(dictionary.getId(), "two files hold a dictionary of this id");
		}

		return new DefaultDictionaries(dictionaries);
	}

	@Override
	public @NotNull Dictionary get(@NotNull String id) {
		Dictionary dictionary = dictionaries.get(id);
		if (dictionary == null) throw new IllegalArgumentException("no file in dictionaries/ holds " + id);

		return dictionary;
	}
}
