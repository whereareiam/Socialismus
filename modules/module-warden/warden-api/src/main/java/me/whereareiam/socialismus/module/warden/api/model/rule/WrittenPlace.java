package me.whereareiam.socialismus.module.warden.api.model.rule;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

/**
 * Where a rule looks: a place by its name, such as {@code dialogue:private}, or parts of one, such as
 * {@code chat: [global, local]}.
 */
@Getter
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class WrittenPlace {
	/**
	 * The name of the {@link me.whereareiam.socialismus.writing.WritingPlace}.
	 */
	private final @NotNull String name;

	/**
	 * The parts of it the rule covers, such as the ids of chats; empty for all of it.
	 */
	private final @NotNull List<String> channels;

	/**
	 * Names a place.
	 *
	 * @param name     the place's name
	 * @param channels the parts of it, none for all of it
	 * @return the place
	 */
	public static @NotNull WrittenPlace of(@NotNull String name, @NotNull String... channels) {
		return new WrittenPlace(name, List.of(channels));
	}

	/**
	 * Reads a place as an admin wrote it.
	 *
	 * @param written the name, or a block of the name and its parts
	 * @return the place
	 * @throws IllegalArgumentException when it is neither
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static @NotNull WrittenPlace read(@NotNull JsonNode written) {
		if (written.isTextual()) return of(written.asText());
		if (written.size() != 1 || !written.isObject())
			throw new IllegalArgumentException("a place is its name, such as dialogue:private, or its name and parts, such as chat: [global]");

		Map.Entry<String, JsonNode> place = written.properties().iterator().next();

		return new WrittenPlace(place.getKey(), channels(place.getValue()));
	}

	/**
	 * Writes the place as an admin would.
	 *
	 * @return the place
	 */
	@JsonValue
	public @NotNull JsonNode write() {
		if (channels.isEmpty()) return JsonNodeFactory.instance.textNode(name);

		ObjectNode block = JsonNodeFactory.instance.objectNode();
		ArrayNode parts = block.putArray(name);
		channels.forEach(parts::add);

		return block;
	}

	@Override
	public String toString() {
		return write().toString();
	}

	private static List<String> channels(JsonNode written) {
		if (written.isNull()) return List.of();
		if (!written.isArray()) return List.of(written.asText());

		return StreamSupport.stream(written.spliterator(), false).map(JsonNode::asText).toList();
	}
}
