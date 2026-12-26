package me.whereareiam.socialismus.module.warden.api.model.rule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;

import java.util.List;

/**
 * What Warden looks for in the texts players write, and what follows. A file in {@code rules/} holds a list of rules.
 */
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class WardenRule {
	/**
	 * The rule's name, the same on every server of a network.
	 */
	private String id;

	/**
	 * Whether the rule is in force.
	 */
	@Builder.Default
	private boolean enabled = true;

	/**
	 * What it looks for.
	 */
	private WrittenCheck check;

	/**
	 * Where it looks; everywhere when left out.
	 */
	private List<WrittenPlace> places;

	/**
	 * What follows when a text breaks it.
	 */
	@Builder.Default
	private Reaction reaction = new Reaction();

	/**
	 * Stricter reactions for players who keep breaking it.
	 */
	private List<Escalation> escalation;

	/**
	 * Whom the rule holds for: players who meet this list, everyone while it is empty.
	 */
	@Builder.Default
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Requirements requires = Requirements.none();
}
