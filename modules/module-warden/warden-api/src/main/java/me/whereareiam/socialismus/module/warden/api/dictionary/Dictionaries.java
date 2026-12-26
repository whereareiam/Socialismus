package me.whereareiam.socialismus.module.warden.api.dictionary;

import org.jetbrains.annotations.NotNull;

/**
 * The dictionaries of {@code dictionaries/}, by their ids.
 */
public interface Dictionaries {
	/**
	 * Returns a dictionary.
	 *
	 * @param id its id
	 * @return the dictionary
	 * @throws IllegalArgumentException when no file holds one of that id
	 */
	@NotNull Dictionary get(@NotNull String id);
}
