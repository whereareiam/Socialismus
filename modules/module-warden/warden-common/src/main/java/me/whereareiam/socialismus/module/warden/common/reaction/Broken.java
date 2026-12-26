package me.whereareiam.socialismus.module.warden.common.reaction;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.warden.api.check.Detection;
import me.whereareiam.socialismus.module.warden.api.model.rule.Reaction;
import me.whereareiam.socialismus.module.warden.common.rule.BoundRule;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A rule a text broke, and how strict the reaction is after the offences before.
 */
@Getter
@RequiredArgsConstructor
public final class Broken {
	private final @NotNull BoundRule rule;
	private final int step;
	private final @NotNull List<Detection.Part> parts;

	public @NotNull Reaction reaction() {
		return rule.reaction(step);
	}
}
