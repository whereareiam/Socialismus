package me.whereareiam.socialismus.module.swapper.common.swapping;

import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swap;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.module.swapper.common.condition.SwapperSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.logging;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.pattern;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.player;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.set;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.swap;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.swapper;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwappingTest {
	private final SocialismusPlayer alice = player("Alice");

	@BeforeEach
	void setUp() {
		logging();
	}

	@Test
	void everyWrittenFormIsSwappedWhereverItStands() {
		SwapperSet swappers = set(swapper("emojis", swap("☺", ":smile:", ":)")));

		assertEquals("☺ hi☺ ☺☺", swapped(swappers, alice, ":) hi:smile: :):smile:"));
	}

	@Test
	void aWordIsSwappedOnlyAsAWordOfItsOwn() {
		SwapperSet swappers = set(swapper("words", swap("one", "an")));

		assertEquals("one banana, one! an1 élan", swapped(swappers, alice, "an banana, an! an1 élan"));
	}

	@Test
	void theLongestMatchWins() {
		SwapperSet swappers = set(swapper("emojis", swap("short", ":)"), swap("long", ":))")));

		assertEquals("long short", swapped(swappers, alice, ":)) :)"));
	}

	@Test
	void whatWasSwappedIsNotSwappedAgain() {
		SwapperSet swappers = set(swapper("chain", swap("b", "a"), swap("c", "b")));

		assertEquals("b c", swapped(swappers, alice, "a b"));
	}

	@Test
	void aPatternSwapsWhatItMatches() {
		SwapperSet swappers = set(
				swapper("links", pattern("[link]", "https?://\\S+")),
				swapper("emojis", swap("/", ":/"))
		);

		assertEquals("see [link] now", swapped(swappers, alice, "see https://example.com/a?b=c now"));
	}

	@Test
	void aPatternSeesWhatStandsBeforeIt() {
		SwapperSet swappers = set(swapper("words", pattern("*", "\\bcat\\b")));

		assertEquals("* concat *", swapped(swappers, alice, "cat concat cat"));
	}

	@Test
	void aBrokenPatternAndAnEmptyMatchChangeNothing() {
		SwapperSet swappers = set(swapper("broken", pattern("*", "(["), pattern("*", "x*"), swap("ok", "yes")));

		assertEquals("ok no", swapped(swappers, alice, "yes no"));
	}

	@Test
	void whatAPlayerMayNotUseStaysAsTypedAndIsNamedOnce() {
		Swapper vip = Swapper.builder().id("vip").requires(ConditionLists.permission("vip")).swaps(List.of(swap("♛", ":crown:"))).build();
		SwapperSet swappers = set(vip, swapper("emojis", swap("☺", ":)")));

		Swapping refused = Swapping.of(swappers, alice, ":crown: :) :crown:", (start, end) -> true);

		assertEquals(1, refused.getMatches().size());
		assertEquals(List.of(":crown:"), refused.refusals().stream().map(Swapping.Refusal::typed).toList());
		assertEquals("♛ ☺", swapped(swappers, player("Bob", "vip"), ":crown: :)"));
	}

	@Test
	void anotherSwapperTakesOverWhereOneRefuses() {
		Swapper vip = Swapper.builder().id("vip").requires(ConditionLists.permission("vip")).swaps(List.of(swap("gold", ":star:"))).build();
		SwapperSet swappers = set(vip, swapper("all", swap("plain", ":star:")));

		assertEquals("plain", swapped(swappers, alice, ":star:"));
		assertTrue(Swapping.of(swappers, alice, ":star:", (start, end) -> true).refusals().isEmpty());
		assertEquals("gold", swapped(swappers, player("Bob", "vip"), ":star:"));
	}

	@Test
	void aPartThatMayNotChangeStays() {
		SwapperSet swappers = set(swapper("emojis", swap("☺", ":)")));

		Swapping swapping = Swapping.of(swappers, alice, ":) :)", (start, end) -> start > 0);

		assertEquals(List.of(3), swapping.getMatches().stream().map(SwapMatcher.Match::start).toList());
	}

	@Test
	void aDisabledSwapperSwapsNothing() {
		SwapperSet swappers = set(Swapper.builder().id("off").enabled(false).swaps(List.of(swap("☺", ":)"))).build());

		assertEquals(":)", swapped(swappers, alice, ":)"));
	}

	private static String swapped(SwapperSet swappers, SocialismusPlayer writer, String text) {
		StringBuilder result = new StringBuilder();
		int cursor = 0;
		for (SwapMatcher.Match match : Swapping.of(swappers, writer, text, (start, end) -> true).getMatches()) {
			Swap swap = match.swap();
			result.append(text, cursor, match.start()).append(swap.getContent().getFirst());
			cursor = match.end();
		}

		return result.append(text.substring(cursor)).toString();
	}
}
