package me.whereareiam.socialismus.module.essentials.common.feature;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.writing.Writing;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;

/**
 * Lets a list decide on a text a player wrote.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Refusals {
	/**
	 * Refuses a text whose writer does not meet a list and tells them why; otherwise what the list records, such as a
	 * cooldown, is recorded once the text is sent.
	 *
	 * @param writing the text
	 * @param verdict what the list says about its writer
	 * @param texts   words the reason
	 * @param prefix  the feature's texts, such as {@code essentials.slow-mode}, which come before Socialismus's own
	 */
	public static void apply(@NotNull Writing writing, @NotNull Verdict verdict, @NotNull ConditionTexts texts, @NotNull String prefix) {
		if (verdict.passed()) {
			writing.whenSent(verdict);
			return;
		}

		Map<String, String> values = writing.channel().map(chat -> Map.of("chat", chat)).orElse(Map.of());
		Optional<Display> reason = verdict instanceof Verdict.Failed failed ? texts.denied(failed, prefix, values) : Optional.empty();
		reason.ifPresentOrElse(writing::refuse, writing::refuse);
	}
}
