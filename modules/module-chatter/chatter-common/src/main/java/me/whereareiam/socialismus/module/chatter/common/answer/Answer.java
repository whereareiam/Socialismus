package me.whereareiam.socialismus.module.chatter.common.answer;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * A question's answer, ready to be shown: its rule, who asked, and what the rule's source wrote.
 */
@Getter
@RequiredArgsConstructor
public final class Answer {
	private final @NotNull AnswerRule rule;

	/**
	 * The name of the player who asked.
	 */
	private final @NotNull String asker;

	/**
	 * What the source wrote; {@code null} for a rule without one.
	 */
	private final @Nullable String text;

	/**
	 * Returns the rule's display with the answer's values.
	 *
	 * @return the display, or empty for a rule that only runs commands
	 */
	public @NotNull Optional<Display> display() {
		if (rule.getDisplay() == null || rule.getDisplay().isEmpty()) return Optional.empty();

		Display display = rule.getDisplay().with("player", asker);

		return Optional.of(text == null ? display : display.with("answer", text));
	}

	/**
	 * Returns the rule's commands with the asker's name in them.
	 *
	 * @return the commands
	 */
	public @NotNull List<String> commands() {
		if (rule.getCommands() == null) return List.of();

		return rule.getCommands().stream().map(command -> command.replace("{player}", asker)).toList();
	}
}
