package me.whereareiam.socialismus.module.swapper.api.model.swapper;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * What a player writes and what takes its place:
 *
 * <pre>{@code
 * - { written: [":smile:", ":)"], content: "☺" }
 * - { pattern: 'https?://\S+', content: "<aqua>{matched}</aqua>" }
 * }</pre>
 */
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Swap {
	/**
	 * The texts that are swapped, exactly as they are written. One that starts or ends with a letter or digit is only
	 * swapped as a word of its own there: {@code an} not in {@code banana}, {@code :smile:} also in {@code hi:smile:}.
	 */
	private @Nullable List<String> written;

	/**
	 * A regular expression whose matches are swapped, beside or instead of the written texts.
	 */
	private @Nullable String pattern;

	/**
	 * What a catalog shows for the pattern, such as {@code https://example.com}; without it, a catalog leaves a swap
	 * out that has only a pattern.
	 */
	private @Nullable String example;

	/**
	 * What takes the place, where {@code {matched}} is what the player typed; of several, one is picked at random each
	 * time. A file may hold one without a list.
	 */
	@JsonFormat(with = {JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY, JsonFormat.Feature.WRITE_SINGLE_ELEM_ARRAYS_UNWRAPPED})
	private @Nullable List<String> content;

	/**
	 * Returns the ways a reader is shown how to write the swap: its written texts, or else its example.
	 *
	 * @return the ways, empty for a pattern without an example
	 */
	public @NotNull List<String> shownForms() {
		if (written != null && !written.isEmpty()) return written;

		return example == null || example.isBlank() ? List.of() : List.of(example);
	}
}
