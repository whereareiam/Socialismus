package me.whereareiam.socialismus.module.warden.api;

import me.whereareiam.socialismus.module.warden.api.model.rule.WardenRule;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The files of {@code rules/}. Warden offers it as the resource {@link WardenResources#RULES}, so a module that brings a
 * check can bring rules that use it, which admins then edit as their own:
 *
 * <pre>{@code
 * checks.register("mymodule:toxicity", check);
 * if (firstStart) rules.add("toxicity", List.of(rule));
 * }</pre>
 */
public interface RuleFiles {
	/**
	 * Writes a file of rules and puts them in force; a file of that name stays as it is. A module adds its rules on its
	 * first start alone, so a file an admin deleted does not come back.
	 *
	 * @param name  the file's name without its ending, such as {@code toxicity}
	 * @param rules the rules
	 * @return whether the file was written
	 */
	boolean add(@NotNull String name, @NotNull List<WardenRule> rules);
}
