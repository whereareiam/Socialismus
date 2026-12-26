package me.whereareiam.socialismus.module.chatter.common.answer;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.api.model.Question;
import me.whereareiam.socialismus.module.chatter.api.source.AnswerSource;
import me.whereareiam.socialismus.module.chatter.api.source.AnswerSources;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/**
 * Writes the answer of a rule: at once for a rule whose display says it all, and once its source answered for one
 * with a {@code source}.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class AnswerWriter {
	private final AnswerSources sources;

	/**
	 * Writes the answer to a question.
	 *
	 * @param rule     the rule that fits it
	 * @param question the question
	 * @return the answer; empty when the rule's source is gone, failed, or had none
	 */
	public @NotNull CompletionStage<Optional<Answer>> write(@NotNull AnswerRule rule, @NotNull Question question) {
		String asker = question.getAsker().getUsername();
		if (rule.getSource() == null) return CompletableFuture.completedFuture(Optional.of(new Answer(rule, asker, null)));

		return sources.find(rule.getSource())
				.map(source -> ask(source, question))
				.orElseGet(() -> CompletableFuture.completedFuture(Optional.empty()))
				.exceptionally(failure -> {
					Logger.severe(failure, "The answer source %s failed", rule.getSource());
					return Optional.empty();
				})
				.thenApply(text -> text
						.filter(written -> !written.isBlank())
						.map(written -> new Answer(rule, asker, written)));
	}

	// A source that throws failed like one whose stage does.
	private static CompletionStage<Optional<String>> ask(AnswerSource source, Question question) {
		try {
			return source.answer(question);
		} catch (RuntimeException failure) {
			return CompletableFuture.failedFuture(failure);
		}
	}
}
