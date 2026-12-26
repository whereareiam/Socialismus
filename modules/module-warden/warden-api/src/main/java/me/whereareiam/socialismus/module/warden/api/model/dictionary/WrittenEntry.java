package me.whereareiam.socialismus.module.warden.api.model.dictionary;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * An entry of a dictionary: a word or phrase as it stands, such as {@code "badword"}, one that is also found inside
 * other words, {@code { text: "badw", part: true }}, or a regular expression, {@code { pattern: "b+a+d+" }}.
 */
@Getter
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class WrittenEntry {
	/**
	 * The word, phrase or website; {@code null} for a pattern.
	 */
	private final @Nullable String text;

	/**
	 * Whether the text is also found inside other words.
	 */
	private final boolean part;

	/**
	 * The regular expression; {@code null} for a text.
	 */
	private final @Nullable String pattern;

	/**
	 * Makes an entry that is found as a whole word or phrase.
	 *
	 * @param text the word, phrase or website
	 * @return the entry
	 */
	public static @NotNull WrittenEntry of(@NotNull String text) {
		return new WrittenEntry(text, false, null);
	}

	/**
	 * Reads an entry as an admin wrote it.
	 *
	 * @param written the text, or a block with {@code text} and {@code part}, or {@code pattern}
	 * @return the entry; one that names neither a text nor a pattern is refused when its dictionary is used
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static @NotNull WrittenEntry read(@NotNull JsonNode written) {
		if (!written.isObject()) return of(written.asText());

		return new WrittenEntry(text(written, "text"), written.path("part").asBoolean(), text(written, "pattern"));
	}

	/**
	 * Writes the entry as an admin would.
	 *
	 * @return the entry
	 */
	@JsonValue
	public @NotNull JsonNode write() {
		JsonNodeFactory nodes = JsonNodeFactory.instance;
		if (pattern != null) return nodes.objectNode().put("pattern", pattern);
		if (!part) return nodes.textNode(text);

		ObjectNode block = nodes.objectNode();
		block.put("text", text);
		block.put("part", true);

		return block;
	}

	@Override
	public String toString() {
		return write().toString();
	}

	private static @Nullable String text(JsonNode written, String key) {
		return written.hasNonNull(key) ? written.get(key).asText() : null;
	}
}
