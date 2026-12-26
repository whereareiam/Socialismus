package me.whereareiam.socialismus.module.warden.api.model.rule;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * What a rule looks for, as an admin wrote it: the name of one check with its settings, such as
 * {@code words: { in: [insults] }}.
 */
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class WrittenCheck {
	private final @NotNull JsonNode written;

	/**
	 * Reads a check.
	 *
	 * @param written the block under {@code check:}, or the name alone of a check that needs no settings
	 * @return the check, as it is written
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static @NotNull WrittenCheck read(@NotNull JsonNode written) {
		return new WrittenCheck(written);
	}

	/**
	 * Returns the names of the checks written, one in a rule that works.
	 *
	 * @return the names
	 */
	public @NotNull List<String> names() {
		if (written.isTextual()) return List.of(written.asText());

		return written.properties().stream().map(Map.Entry::getKey).toList();
	}

	/**
	 * Returns the settings of a check.
	 *
	 * @param name the check's name
	 * @return the settings, an empty block when none are written
	 */
	public @NotNull JsonNode settings(@NotNull String name) {
		return written.hasNonNull(name) ? written.get(name) : JsonNodeFactory.instance.objectNode();
	}

	/**
	 * Writes the check as an admin would.
	 *
	 * @return the check
	 */
	@JsonValue
	public @NotNull JsonNode write() {
		return written;
	}

	@Override
	public String toString() {
		return written.toString();
	}
}
