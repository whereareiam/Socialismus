package me.whereareiam.socialismus.module.chatter.api.exception;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * A rule in {@code answers/} that cannot work as it is written.
 */
@Getter
public class InvalidRuleException extends RuntimeException {
	/**
	 * The id of the rule.
	 */
	private final @NotNull String rule;

	public InvalidRuleException(@NotNull String rule, @NotNull String problem) {
		super("answers." + rule + ": " + problem);
		this.rule = rule;
	}
}
