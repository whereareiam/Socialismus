package me.whereareiam.socialismus.module.warden.common.rule;

import me.whereareiam.socialismus.module.warden.api.check.Check;
import me.whereareiam.socialismus.module.warden.api.check.Detection;
import me.whereareiam.socialismus.module.warden.api.check.Detector;
import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionaries;
import me.whereareiam.socialismus.module.warden.api.exception.InvalidDictionaryException;
import me.whereareiam.socialismus.module.warden.api.exception.InvalidRuleException;
import me.whereareiam.socialismus.module.warden.common.TestWarden;
import me.whereareiam.conditia.model.NoSettings;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Rules that cannot work are refused with a reason an admin understands, and rules follow the checks modules offer.
 */
class WardenRulesTest {
	private final TestWarden warden = new TestWarden().dictionaries("{ id: insults, entries: [badword] }");

	@ParameterizedTest
	@CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
			{ check: links }                                                                  | rules.?: a rule needs an id
			{ id: a }                                                                         | rules.a: its check names exactly one of
			{ id: a, check: { links: {}, caps: { percent: 70 } } }                            | rules.a: its check names exactly one of
			{ id: a, check: { word: { in: [insults] } } }                                     | rules.a: there is no check word;
			{ id: a, check: words }                                                           | rules.a: words names the dictionaries to look for
			{ id: a, check: { words: { in: [insult] } } }                                     | rules.a: no file in dictionaries/ holds insult
			{ id: a, check: { words: { inn: [insults] } } }                                   | rules.a: Unrecognized field "inn"
			{ id: a, check: { caps: { minimumLength: 8 } } }                                  | rules.a: caps needs a percent from 1 to 100
			{ id: a, check: { flood: { messages: 5 } } }                                      | rules.a: flood needs messages
			{ id: a, check: { repeated: { times: 1, within: 1m } } }                          | rules.a: repeated needs times
			{ id: a, check: { flood: { messages: 5, within: 5s } }, reaction: { outcome: censor } } | rules.a: outcome: censor needs a part of the text
			{ id: a, check: links, escalation: [{ offences: 1, within: 1h, reaction: {} }] }  | rules.a: a step of its escalation needs offences
			{ id: a, check: links, escalation: [{ offences: 3, reaction: {} }] }              | rules.a: a step of its escalation needs within
			{ id: a, check: links, escalation: [{ offences: 3, within: 60d, reaction: {} }] } | rules.a: its escalation looks back further
			{ id: a, check: links, escalation: [{ offences: 3, within: 1h }] }                | rules.a: a step of its escalation needs a reaction
			""")
	void aRuleThatCannotWorkSaysWhy(String rule, String problem) {
		InvalidRuleException refused = assertThrows(InvalidRuleException.class, () -> warden.rules("rules: [" + rule + "]"));

		assertTrue(refused.getMessage().startsWith(problem), refused.getMessage());
	}

	@Test
	void twoRulesMayNotShareAnId() {
		assertThrows(InvalidRuleException.class, () -> warden.rules("rules: [{ id: a, check: links }, { id: a, check: links }]"));
	}

	@Test
	void aDictionaryThatCannotWorkSaysWhy() {
		InvalidDictionaryException refused = assertThrows(InvalidDictionaryException.class,
				() -> warden.dictionaries("{ id: insults, entries: [{ pattern: \"b(ad\" }] }").rules("rules: []"));

		assertTrue(refused.getMessage().startsWith("dictionaries.insults: the pattern b(ad has an error"), refused.getMessage());
	}

	@Test
	void aRuleThatIsNotEnabledIsNotLookedAt() {
		warden.rules("rules: [{ id: a, enabled: false }]");

		assertEquals(0, warden.rules.book().getRules().size());
	}

	@Test
	void aReloadThatCannotWorkKeepsTheRules() {
		warden.rules("rules: [{ id: a, check: links }]");
		assertThrows(InvalidRuleException.class, () -> warden.rules("rules: [{ id: b }]"));

		warden.rules.onReloaded(null);

		assertTrue(warden.rules.book().rule("a").isPresent());
		verify(warden.log).severe(contains("Keeping Warden's rules"), any(Object[].class));
	}

	@Test
	void aRuleIsOffWhileNoModuleOffersItsCheck_WhichIsSaidOnce() {
		warden.rules("rules: [{ id: toxic, check: \"plus:toxicity\" }]");

		warden.writes(warden.player("Alice"), "one");
		warden.writes(warden.player("Bob"), "two");
		verify(warden.log, times(1)).warn(contains("is off"), any(), any());
		assertFalse(warden.rules.book().rule("toxic").isPresent());

		warden.checks.register("plus:toxicity", new Always());
		assertTrue(warden.writes(warden.player("Carol"), "three").isRefused());

		warden.checks.unregister("plus:toxicity");
		assertFalse(warden.writes(warden.player("Dave"), "four").isRefused());
	}

	private static final class Always implements Check<NoSettings> {
		@Override
		public @NotNull Class<NoSettings> settings() {
			return NoSettings.class;
		}

		@Override
		public @NotNull Detector prepare(@NotNull NoSettings settings, @NotNull Dictionaries dictionaries) {
			return writing -> Detection.found();
		}
	}
}
