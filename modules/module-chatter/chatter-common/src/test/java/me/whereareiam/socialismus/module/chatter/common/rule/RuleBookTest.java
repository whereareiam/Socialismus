package me.whereareiam.socialismus.module.chatter.common.rule;

import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.chatter.api.exception.InvalidRuleException;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.api.type.AnswerAudience;
import me.whereareiam.socialismus.module.chatter.api.type.QuestionVisibility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static me.whereareiam.socialismus.module.chatter.common.TestChatter.conditions;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.logging;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.message;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.player;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.requires;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.rule;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.texts;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuleBookTest {
	private final TestTexts texts = texts();
	private final SocialismusPlayer alice = player(texts, "Alice");

	@BeforeEach
	void setUp() {
		logging();
	}

	@Test
	void theHighestPriorityAnswers_AndTheEarlierRuleAmongEquals() {
		RuleBook book = bind(
				rule("land", "land", "a").build(),
				rule("claim", "claim", "b").priority(5).build(),
				rule("claims", "claim*", "c").priority(5).build()
		);

		assertEquals("claim", answers(book, "how do i claim land"));
		assertEquals("claims", answers(book, "claiming land"));
		assertEquals("land", answers(book, "nice land"));
		assertNull(answers(book, "hello"));
	}

	@Test
	void aRuleOnCooldownLetsTheNextAnswer() {
		RuleBook book = bind(
				rule("first", "land", "a").priority(1).requires(requires("[{ content: { words: land } }, { cooldown: 1m }]")).build(),
				rule("second", "land", "b").build()
		);

		assertInstanceOf(Verdict.Passed.class, search(book, "land").verdict()).record();

		assertEquals("second", answers(book, "land"));
	}

	@Test
	void aRefusalCountsOnlyWhenItsLineSaysWhatToTell() {
		RuleBook book = bind(
				rule("silent", "land", "a").requires(requires("[{ content: { words: land } }, { content: never }]")).build(),
				rule("told", "land", "b").requires(requires("[{ content: { words: land } }, { content: never, denied: Not now }]")).build()
		);

		RuleBook.Search land = search(book, "land");
		assertNull(land.rule());
		assertEquals("answers.told.requires[1].content", assertNotNullRefusal(land).path());
		assertNull(search(book, "sea").refusal());
	}

	@Test
	void aRuleWhoseSourceIsMissingLetsTheNextAnswer_UntilItIsThere() {
		RuleBook book = bind(
				rule("ai", "land", "{answer}").priority(1).source("chatterplus:ai").build(),
				rule("plain", "land", "b").build()
		);

		assertEquals("plain", answers(book, "land"));
		assertEquals("ai", book.search(message(alice, "land"), "chatterplus:ai"::equals).rule().getId());
	}

	@Test
	void disabledRulesAndSecondOnesOfAnIdAreLeftOut() {
		RuleBook book = bind(
				rule("off", "land", "a").enabled(false).display(null).build(),
				rule("land", "land", "b").build(),
				rule("land", "sea", "c").build()
		);

		assertTrue(book.rule("off").isEmpty());
		assertEquals("land", answers(book, "land"));
		assertNull(answers(book, "sea"));
	}

	@Test
	void aRuleThatCannotWorkIsNamed() {
		assertNamed("empty", AnswerRule.builder().id("empty").build());
		assertNamed("hidden", rule("hidden", "land", "a").question(QuestionVisibility.HIDE).audience(AnswerAudience.CHAT).build());
		assertNamed("mute", rule("mute", "land", "a").display(null).commands(List.of("say hi")).source("chatterplus:ai").build());
	}

	@Test
	void aListThatCannotBeBoundIsNamed() {
		AnswerRule broken = rule("broken", "land", "a").requires(requires("- nothing: here")).build();

		ConditionException exception = assertThrows(ConditionException.class, () -> bind(broken));

		assertEquals("answers.broken.requires[0].nothing", exception.getPath());
	}

	private void assertNamed(String id, AnswerRule rule) {
		assertEquals(id, assertThrows(InvalidRuleException.class, () -> bind(rule)).getRule());
	}

	private static Verdict.Failed assertNotNullRefusal(RuleBook.Search search) {
		assertNotNull(search.refusal());

		return search.refusal();
	}

	private RuleBook bind(AnswerRule... rules) {
		return RuleBook.bind(conditions(), texts.conditionTexts(), List.of(rules));
	}

	private RuleBook.Search search(RuleBook book, String text) {
		return book.search(message(alice, text), source -> false);
	}

	private String answers(RuleBook book, String text) {
		AnswerRule rule = search(book, text).rule();

		return rule == null ? null : rule.getId();
	}
}
