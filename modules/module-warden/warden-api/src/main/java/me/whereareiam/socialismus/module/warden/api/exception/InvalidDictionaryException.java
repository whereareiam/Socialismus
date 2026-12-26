package me.whereareiam.socialismus.module.warden.api.exception;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * A dictionary in {@code dictionaries/} that cannot work as it is written.
 */
@Getter
public class InvalidDictionaryException extends RuntimeException {
	/**
	 * The id of the dictionary.
	 */
	private final @NotNull String dictionary;

	public InvalidDictionaryException(@NotNull String dictionary, @NotNull String problem) {
		super("dictionaries." + dictionary + ": " + problem);
		this.dictionary = dictionary;
	}
}
