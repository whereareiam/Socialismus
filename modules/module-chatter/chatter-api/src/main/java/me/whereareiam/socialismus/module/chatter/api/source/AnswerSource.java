package me.whereareiam.socialismus.module.chatter.api.source;

import me.whereareiam.socialismus.module.chatter.api.model.Question;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.concurrent.CompletionStage;

/**
 * Where the text of an answer comes from, such as a search or a language model. A rule names it in {@code source},
 * and its display shows the text as {@code {answer}}.
 */
@FunctionalInterface
public interface AnswerSource {
	/**
	 * Answers a question. It may be called on the server's main thread, so do slow work elsewhere and complete the
	 * stage when it is done.
	 *
	 * @param question the question, which the rule's {@code requires} let through
	 * @return the answer as plain text, or empty when there is none; it always completes, and a failure counts as no
	 *         answer
	 */
	@NotNull CompletionStage<Optional<String>> answer(@NotNull Question question);
}
