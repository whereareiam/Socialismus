package me.whereareiam.socialismus.module.chatter.common;

import me.whereareiam.socialismus.common.player.DefaultPlayerCommands;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.chatter.api.ChatterService;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.api.text.GeneratedChatterMessages;
import me.whereareiam.socialismus.module.chatter.api.type.AnswerAudience;
import me.whereareiam.socialismus.module.chatter.common.answer.AnswerDelivery;
import me.whereareiam.socialismus.module.chatter.common.answer.AnswerWriter;
import me.whereareiam.socialismus.module.chatter.common.answer.DefaultAnswerSources;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.PlatformInteractor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static me.whereareiam.socialismus.module.chatter.common.TestChatter.logging;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.player;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.requires;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.rule;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.rules;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.shown;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.texts;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DefaultChatterServiceTest {
	private static final String UNKNOWN = "I don't know that one.";

	private final TestTexts texts = texts();
	private final SocialismusPlayer alice = player(texts, "Alice");
	private final DefaultAnswerSources sources = new DefaultAnswerSources();
	private final PlatformInteractor platform = mock(PlatformInteractor.class);

	@BeforeEach
	void setUp() {
		logging();
	}

	@Test
	void answersItsAsker_WhateverTheAudience_AndRunsTheCommands() {
		ask("any kit?", rule("kit", "kit", "Here").audience(AnswerAudience.CHAT).commands(List.of("kit starter {player}")).build());

		assertEquals(List.of("Here"), shown(alice));
		verify(platform).runAsConsole("kit starter Alice");
	}

	@Test
	void tellsWhenNothingFits() {
		ask("hello", rule("kit", "kit", "Here").build());

		assertUnknown();
	}

	@Test
	void tellsWhatTheRefusingLineSays_AndCountsAnAnswerAtOnce() {
		ChatterService service = service(rule("kit", "kit", "Here")
				.requires(requires("[{ content: { words: kit } }, { cooldown: 1m, denied: 'Wait {remaining}' }]"))
				.build());

		service.ask(alice, "kit");
		service.ask(alice, "kit");

		assertEquals(List.of("Here", "Wait 1m"), shown(alice));
	}

	@Test
	void tellsWhenTheSourceHasNoAnswer() {
		sources.register("chatterplus:ai", question -> CompletableFuture.completedFuture(Optional.empty()));

		ask("why", rule("ai", "why", "{answer}").source("chatterplus:ai").build());

		assertUnknown();
	}

	private void assertUnknown() {
		assertEquals(1, shown(alice).size());
		assertTrue(shown(alice).getFirst().endsWith(UNKNOWN), shown(alice).getFirst());
	}

	private void ask(String question, AnswerRule... rules) {
		service(rules).ask(alice, question);
	}

	private ChatterService service(AnswerRule... rules) {
		PlayerRegistry players = mock(PlayerRegistry.class);
		when(players.getPlayerData(alice.getUniqueId())).thenReturn(Optional.of(alice));

		return new DefaultChatterService(
				rules(texts, sources, rules),
				new AnswerWriter(sources),
				new AnswerDelivery(texts, players, new DefaultPlayerCommands(platform)),
				new GeneratedChatterMessages(),
				texts.conditionTexts()
		);
	}
}
