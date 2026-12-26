package me.whereareiam.socialismus.module.warden.common;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.module.warden.api.check.Detection;
import me.whereareiam.socialismus.module.warden.common.offence.DefaultOffenceService;
import me.whereareiam.socialismus.module.warden.common.reaction.Broken;
import me.whereareiam.socialismus.module.warden.common.reaction.Reactions;
import me.whereareiam.socialismus.module.warden.common.rule.BoundRule;
import me.whereareiam.socialismus.module.warden.common.rule.RuleBook;
import me.whereareiam.socialismus.module.warden.common.rule.WardenRules;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.WritingHandler;
import me.whereareiam.socialismus.writing.Writings;
import me.whereareiam.socialismus.writing.type.WritingStep;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Looks at every text players write, wherever they write it, with each rule that covers it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Moderator implements WritingHandler {
	private final WardenRules rules;
	private final DefaultOffenceService offences;
	private final Reactions reactions;
	private final Writings writings;

	@Override
	public @NotNull WritingStep step() {
		return WritingStep.MODERATE;
	}

	@Override
	public void handle(@NotNull Writing writing) {
		RuleBook book = rules.book();
		book.reportMissing(writings.places());
		if (book.getRules().isEmpty() || book.bypasses(writing.sender())) return;

		// Every rule looks, also after one that refuses, so spam is counted and the staff learns of all of them.
		List<Broken> broken = new ArrayList<>();
		for (BoundRule rule : book.getRules()) {
			if (!rule.covers(writing)) continue;

			Verdict verdict = rule.holdsFor(writing.sender());
			if (!verdict.passed()) continue;

			switch (rule.getDetector().detect(writing)) {
				case Detection.None ignored -> {
				}
				case Detection.Found found -> broken.add(broken(writing, rule, verdict, found));
				case Detection.Later later -> follow(writing, writing.text(), rule, verdict, later);
			}
		}

		if (!broken.isEmpty()) reactions.react(writing, broken);
	}

	private Broken broken(Writing writing, BoundRule rule, Verdict verdict, Detection.Found found) {
		if (verdict instanceof Verdict.Passed passed) passed.record();

		return new Broken(rule, rule.step(offences.count(writing.sender(), rule.getId())), found.parts());
	}

	// Waits until the text was sent, so there is something to take back; one that never was is no offence.
	private void follow(Writing writing, String text, BoundRule rule, Verdict verdict, Detection.Later later) {
		writing.whenSent(() -> later.answer().whenComplete((detection, failure) -> {
			if (failure != null) {
				Logger.severe(failure, "The check %s of the rule %s failed", rule.getCheck(), rule.getId());
				return;
			}

			if (detection instanceof Detection.Found found) reactions.reactLate(writing, text, broken(writing, rule, verdict, found));
		}));
	}
}
