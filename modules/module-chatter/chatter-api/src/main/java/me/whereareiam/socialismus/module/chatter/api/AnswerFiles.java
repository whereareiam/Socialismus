package me.whereareiam.socialismus.module.chatter.api;

import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The files of {@code answers/}. Chatter offers it as the resource {@link ChatterResources#ANSWERS}, so a module that
 * brings a source can bring answers that use it, which admins then edit as their own:
 *
 * <pre>{@code
 * sources.register("mymodule:faq", source);
 * if (firstStart) answers.add("faq", List.of(rule));
 * }</pre>
 */
public interface AnswerFiles {
	/**
	 * Writes a file of answers and puts them in force; a file of that name stays as it is. A module adds its answers on
	 * its first start alone, so a file an admin deleted does not come back.
	 *
	 * @param name    the file's name without its ending, such as {@code faq}
	 * @param answers the answers
	 * @return whether the file was written
	 */
	boolean add(@NotNull String name, @NotNull List<AnswerRule> answers);
}
