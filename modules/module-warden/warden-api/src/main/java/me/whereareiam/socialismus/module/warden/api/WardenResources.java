package me.whereareiam.socialismus.module.warden.api;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.model.resource.ResourceKey;
import me.whereareiam.socialismus.module.warden.api.check.Checks;

/**
 * The resources Warden registers for other modules.
 *
 * <pre>{@code
 * resources.get(WardenResources.CHECKS).ifPresent(checks -> checks.register("mymodule:toxicity", check));
 * }</pre>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WardenResources {
	/**
	 * What the rules in {@code rules/} may look for.
	 */
	public static final ResourceKey<Checks> CHECKS = ResourceKey.create("warden", "checks", Checks.class);

	/**
	 * The files of {@code rules/}, for the rules a module brings with its check.
	 */
	public static final ResourceKey<RuleFiles> RULES = ResourceKey.create("warden", "rules", RuleFiles.class);
}
