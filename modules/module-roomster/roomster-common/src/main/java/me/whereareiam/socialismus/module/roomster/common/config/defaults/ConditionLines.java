package me.whereareiam.socialismus.module.roomster.common.config.defaults;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.conditia.model.Node;
import me.whereareiam.conditia.model.Requirements;

import java.util.Arrays;
import java.util.List;

/**
 * Writes the lists of the default files line by line, as an admin would.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class ConditionLines {
	static Requirements of(Node.Mapping... lines) {
		return Requirements.of(new Node.Sequence(List.of(lines)));
	}

	/**
	 * A line of one condition whose value is a list, such as {@code roomster:member: [recipient, message]}.
	 */
	static Node.Mapping line(String condition, String... values) {
		return Node.Mapping.of(condition, new Node.Sequence(Arrays.stream(values).<Node>map(Node.Scalar::new).toList()));
	}

	/**
	 * A line that holds when the line inside does not.
	 */
	static Node.Mapping not(Node.Mapping line) {
		return Node.Mapping.of("not", line);
	}
}
