package me.whereareiam.socialismus.module.warden.common.rule;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.warden.api.exception.InvalidRuleException;
import me.whereareiam.socialismus.module.warden.api.model.rule.Escalation;
import me.whereareiam.socialismus.module.warden.api.model.rule.Reaction;
import me.whereareiam.socialismus.module.warden.api.model.rule.WardenRule;
import me.whereareiam.socialismus.module.warden.api.type.Outcome;
import me.whereareiam.socialismus.module.warden.common.offence.DefaultOffenceService;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Refuses rules that cannot work as they are written, saying why.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class RuleCheck {
	static void check(@NotNull WardenRule rule, @NotNull Duration forgetAfter) {
		if (rule.getId() == null || rule.getId().isBlank()) throw new InvalidRuleException("?", "a rule needs an id");
		if (rule.getCheck() == null || rule.getCheck().names().size() != 1)
			throw new InvalidRuleException(rule.getId(), "its check names exactly one of words, links, repeated, flood, caps or a check of a module");

		List<Escalation> steps = escalation(rule);
		steps.forEach(step -> check(rule, step, forgetAfter));
		if (steps.stream().map(Escalation::getOffences).distinct().count() != steps.size())
			throw new InvalidRuleException(rule.getId(), "two steps of its escalation have the same number of offences");
	}

	static void checkCensoring(@NotNull WardenRule rule, @NotNull String check, boolean censoring) {
		if (censoring) return;

		boolean censors = Stream.concat(Stream.of(rule.getReaction()), escalation(rule).stream().map(Escalation::getReaction))
				.anyMatch(reaction -> reaction != null && reaction.getOutcome() == Outcome.CENSOR);
		if (censors)
			throw new InvalidRuleException(rule.getId(), "outcome: censor needs a part of the text to replace, which " + check + " does not find; use refuse or allow");
	}

	static @NotNull List<Escalation> strictestFirst(@NotNull WardenRule rule) {
		return escalation(rule).stream()
				.sorted(Comparator.comparingInt(Escalation::getOffences).reversed())
				.toList();
	}

	private static void check(WardenRule rule, Escalation step, Duration forgetAfter) {
		if (step.getOffences() < 2 || step.getOffences() > DefaultOffenceService.KEPT)
			throw new InvalidRuleException(rule.getId(), "a step of its escalation needs offences from 2 to " + DefaultOffenceService.KEPT);
		if (step.getWithin() == null || !step.getWithin().isPositive())
			throw new InvalidRuleException(rule.getId(), "a step of its escalation needs within, such as 1h");
		if (step.getWithin().compareTo(forgetAfter) > 0)
			throw new InvalidRuleException(rule.getId(), "its escalation looks back further than forgetAfter in settings remembers offences");

		Reaction reaction = step.getReaction();
		if (reaction == null) throw new InvalidRuleException(rule.getId(), "a step of its escalation needs a reaction");
	}

	private static List<Escalation> escalation(WardenRule rule) {
		return rule.getEscalation() == null ? List.of() : rule.getEscalation();
	}
}
