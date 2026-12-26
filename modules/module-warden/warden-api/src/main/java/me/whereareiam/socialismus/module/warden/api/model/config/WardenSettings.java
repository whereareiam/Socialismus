package me.whereareiam.socialismus.module.warden.api.model.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;

import java.time.Duration;

/**
 * Warden's {@code settings}.
 */
@Getter
@Setter
@ToString
public class WardenSettings {
	/**
	 * How long the staff is not told again that a player broke the same rules, so a flood of messages does not become
	 * a flood of notices.
	 */
	private Duration noticePause;

	/**
	 * What {@code outcome: censor} puts in the place of a word or a link.
	 */
	private String censor;

	/**
	 * How long an offence counts; afterwards it is forgotten.
	 */
	private Duration forgetAfter;

	/**
	 * Whom every rule leaves alone: players who meet this list; nobody while it is empty.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Requirements bypass = Requirements.none();

	/**
	 * Who is told when a player breaks a rule: players who meet this list; nobody while it is empty.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Requirements staff = Requirements.none();
}
