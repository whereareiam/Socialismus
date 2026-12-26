package me.whereareiam.socialismus.module.warden.api.dictionary;

import me.whereareiam.socialismus.writing.Writing;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A named list of words, phrases, patterns or websites. It only knows what is in it; a rule says what it is used for.
 */
public interface Dictionary {
	/**
	 * Finds its entries in a text, ignoring case.
	 *
	 * @param text the text
	 * @return where they stand, in no order; they may overlap
	 */
	@NotNull List<Writing.Part> find(@NotNull String text);

	/**
	 * Returns whether it lists a web address: an entry such as {@code example.com} covers the site and its subdomains,
	 * {@code example.com/forum} only what lies below that path, and a pattern the addresses it matches as a whole.
	 *
	 * @param address the address, such as {@code https://www.example.com/shop}
	 * @return whether it does
	 */
	boolean lists(@NotNull String address);
}
