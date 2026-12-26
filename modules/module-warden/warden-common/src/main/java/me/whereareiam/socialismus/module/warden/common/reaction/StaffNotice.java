package me.whereareiam.socialismus.module.warden.common.reaction;

import lombok.Builder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * What the staff is told of a text that broke rules.
 */
@Getter
@Builder
public final class StaffNotice {
	/**
	 * The name of the player who wrote it.
	 */
	private final @NotNull String player;

	/**
	 * The ids of every rule it broke.
	 */
	private final @NotNull List<String> rules;

	/**
	 * Where it was written, such as {@code chat global}.
	 */
	private final @NotNull String place;

	/**
	 * What was written; {@code null} when it is confidential.
	 */
	private final @Nullable String message;

	/**
	 * The id of the rule whose words the notice takes.
	 */
	private final @NotNull String wordedBy;

	/**
	 * The step of that rule's escalation, {@link me.whereareiam.socialismus.module.warden.common.rule.BoundRule#FIRST}
	 * for its own reaction.
	 */
	private final int step;
}
