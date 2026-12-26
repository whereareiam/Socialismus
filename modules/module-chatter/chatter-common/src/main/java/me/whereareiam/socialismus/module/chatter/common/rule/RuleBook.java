package me.whereareiam.socialismus.module.chatter.common.rule;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.conditia.model.Situation;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.module.chatter.api.exception.InvalidRuleException;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.api.type.AnswerAudience;
import me.whereareiam.socialismus.module.chatter.api.type.QuestionVisibility;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import static me.whereareiam.socialismus.model.condition.ConditionParts.MESSAGE;
import static me.whereareiam.socialismus.model.condition.ConditionParts.SENDER;

/**
 * One generation of the enabled rules with their lists bound, highest priority first.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class RuleBook {
	private final Map<String, BoundRule> rules;
	private final Set<String> missingSources = ConcurrentHashMap.newKeySet();

	/**
	 * A book without rules.
	 */
	public static @NotNull RuleBook empty() {
		return new RuleBook(Map.of());
	}

	/**
	 * Binds the lists of the enabled rules.
	 *
	 * @param conditions binds the lists
	 * @param texts      checks the texts the lists carry
	 * @param rules      the rules of every file, in order
	 * @return the book
	 * @throws InvalidRuleException                                 when a rule cannot work as it is written
	 * @throws me.whereareiam.conditia.exception.ConditionException when a list cannot be bound; nothing stays bound
	 */
	public static @NotNull RuleBook bind(@NotNull Conditions conditions, @NotNull ConditionTexts texts, @NotNull List<AnswerRule> rules) {
		Map<String, BoundRule> bound = new LinkedHashMap<>();
		try {
			for (AnswerRule rule : ordered(rules)) {
				Requirements requires = rule.getRequires() == null ? Requirements.none() : rule.getRequires();
				Place place = conditions.place("answers." + rule.getId() + ".requires", requires, SENDER, MESSAGE);
				bound.put(rule.getId(), new BoundRule(rule, place));
				texts.checked(place);
			}
		} catch (RuntimeException failure) {
			bound.values().forEach(rule -> rule.place().close());
			throw failure;
		}

		return new RuleBook(Collections.unmodifiableMap(bound));
	}

	// Sorting keeps the order of the files among equal priorities.
	private static List<AnswerRule> ordered(List<AnswerRule> rules) {
		Map<String, AnswerRule> enabled = new LinkedHashMap<>();
		for (AnswerRule rule : rules) {
			if (!rule.isEnabled()) continue;

			check(rule);
			if (enabled.putIfAbsent(rule.getId(), rule) != null)
				Logger.warn("Chatter knows the answer %s already; the second one is left out", rule.getId());
		}

		List<AnswerRule> ordered = new ArrayList<>(enabled.values());
		ordered.sort(Comparator.comparingInt(AnswerRule::getPriority).reversed());

		return ordered;
	}

	private static void check(AnswerRule rule) {
		if (rule.getId() == null || rule.getId().isBlank()) throw new InvalidRuleException("?", "a rule needs an id");

		boolean shows = rule.getDisplay() != null && !rule.getDisplay().isEmpty();
		boolean runs = rule.getCommands() != null && !rule.getCommands().isEmpty();
		if (!shows && !runs) throw new InvalidRuleException(rule.getId(), "it needs a display or commands");
		if (rule.getSource() != null && !shows) throw new InvalidRuleException(rule.getId(), "its source needs a display that shows {answer}");
		if (rule.getQuestion() == QuestionVisibility.HIDE && rule.getAudience() == AnswerAudience.CHAT)
			throw new InvalidRuleException(rule.getId(), "question: HIDE hides the question from those audience: CHAT would answer; use one of them");
	}

	/**
	 * Finds the rule that answers a question: the first whose source is there and whose {@code requires} the asker
	 * and the question meet.
	 *
	 * @param question the question, with its asker as sender
	 * @param sources  whether an answer source is there, by its id
	 * @return what was found
	 */
	public @NotNull Search search(@NotNull ChatMessage question, @NotNull Predicate<String> sources) {
		Situation situation = Situation.of(SENDER, question.getSender()).and(MESSAGE, question);
		Verdict.Failed refusal = null;
		for (BoundRule bound : rules.values()) {
			if (!hasSource(bound.rule(), sources)) continue;

			Verdict verdict = bound.place().check(situation);
			if (verdict.passed()) return new Search(bound.rule(), verdict, null);
			if (refusal == null && verdict instanceof Verdict.Failed failed && failed.wording(ConditionTexts.Word.DENIED.word()).isPresent())
				refusal = failed;
		}

		return new Search(null, null, refusal);
	}

	// The module that offers a source may start after Chatter, so its absence shows only when a question comes.
	private boolean hasSource(AnswerRule rule, Predicate<String> sources) {
		if (rule.getSource() == null || sources.test(rule.getSource())) return true;
		if (missingSources.add(rule.getId()))
			Logger.warn("The answer %s is off: no module offers its source %s", rule.getId(), rule.getSource());

		return false;
	}

	/**
	 * Finds an enabled rule by its id.
	 *
	 * @param id the rule's id
	 * @return the rule
	 */
	public @NotNull Optional<AnswerRule> rule(@NotNull String id) {
		return Optional.ofNullable(rules.get(id)).map(BoundRule::rule);
	}

	/**
	 * Closes the lists of the rules and the conditions of their displays, which Keystone checks.
	 *
	 * @param successor the book used from now on, whose displays stay open
	 */
	public void close(@NotNull RuleBook successor) {
		Set<Display> kept = Collections.newSetFromMap(new IdentityHashMap<>());
		successor.rules.values().forEach(bound -> kept.add(bound.rule().getDisplay()));

		for (BoundRule bound : rules.values()) {
			bound.place().close();
			Display display = bound.rule().getDisplay();
			if (display != null && !kept.contains(display)) display.close();
		}
	}

	/**
	 * What a question found.
	 *
	 * @param rule    the rule that answers it, or {@code null}
	 * @param verdict why it does, to record once the question counts; {@code null} without a rule
	 * @param refusal without a rule, the first refusal by a line that says what to tell the asker, or {@code null}
	 */
	public record Search(@Nullable AnswerRule rule, @Nullable Verdict verdict, @Nullable Verdict.Failed refusal) {
	}

	private record BoundRule(AnswerRule rule, Place place) {
	}
}
