package me.whereareiam.socialismus.module.warden.api.model.rule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.Duration;

/**
 * A stricter reaction for a player who keeps breaking a rule: from the offence on that is number {@code offences}
 * {@code within} that time. Where several fit, the one with the most offences counts.
 */
@Getter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Escalation {
	/**
	 * How many offences it takes, the current one included.
	 */
	private int offences;

	/**
	 * How far back offences count.
	 */
	private Duration within;

	/**
	 * What follows instead of the rule's own reaction.
	 */
	private Reaction reaction;
}
