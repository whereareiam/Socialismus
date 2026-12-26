package me.whereareiam.socialismus.module.swapper.common;

import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.pattern;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.player;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.service;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.swap;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.swapper;
import static org.junit.jupiter.api.Assertions.assertEquals;

class WrittenCompletionsTest {
	@Test
	void aPlayerIsOfferedTheWrittenFormsOfWhatTheyMayUse() {
		WrittenCompletions completions = new WrittenCompletions(service(List.of(
				swapper("emojis", swap("☺", ":smile:", ":)"), pattern("*", "x+")),
				swapper("vip", swap("♛", ":crown:")).toBuilder().requires(ConditionLists.permission("vip")).build(),
				Swapper.builder().id("quiet").suggest(false).swaps(List.of(swap("on my way", "omw"))).build()
		)));

		assertEquals(List.of(":smile:", ":)"), completions.words(player("Alice")));
		assertEquals(List.of(":smile:", ":)", ":crown:"), completions.words(player("Bob", "vip")));
	}
}
