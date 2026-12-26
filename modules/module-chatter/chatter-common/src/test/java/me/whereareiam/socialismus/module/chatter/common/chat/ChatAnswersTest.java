package me.whereareiam.socialismus.module.chatter.common.chat;

import me.whereareiam.socialismus.common.player.DefaultPlayerCommands;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.event.chat.ChatDeliveredEvent;
import me.whereareiam.socialismus.event.chat.ChatHeldBackEvent;
import me.whereareiam.socialismus.event.chat.history.MessageRemovedEvent;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.scheduler.DelayedRunnableTask;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterSettings;
import me.whereareiam.socialismus.module.chatter.api.type.AnswerAudience;
import me.whereareiam.socialismus.module.chatter.api.type.QuestionVisibility;
import me.whereareiam.socialismus.module.chatter.common.answer.AnswerDelivery;
import me.whereareiam.socialismus.module.chatter.common.answer.AnswerWriter;
import me.whereareiam.socialismus.module.chatter.common.answer.DefaultAnswerSources;
import me.whereareiam.socialismus.module.chatter.common.answer.RemoteAnswers;
import me.whereareiam.socialismus.module.chatter.common.config.defaults.ChatterSettingsDefaults;
import me.whereareiam.socialismus.module.chatter.common.rule.ChatterRules;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.WorkerProcessor;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.service.Scheduler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static me.whereareiam.socialismus.module.chatter.common.TestChatter.logging;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.message;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.player;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.rule;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.rules;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.shown;
import static me.whereareiam.socialismus.module.chatter.common.TestChatter.texts;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ChatAnswersTest {
	private final TestTexts texts = texts();
	private final SocialismusPlayer alice = player(texts, "Alice");
	private final SocialismusPlayer bob = player(texts, "Bob");
	private final DefaultAnswerSources sources = new DefaultAnswerSources();
	private final PlayerRegistry players = mock(PlayerRegistry.class);
	private final PlatformInteractor platform = mock(PlatformInteractor.class);
	private final Scheduler scheduler = mock(Scheduler.class);
	private final RemoteAnswers.Publisher elsewhere = mock(RemoteAnswers.Publisher.class);

	private QuestionReader reader;
	private ChatAnswers answers;

	@BeforeEach
	void setUp() {
		logging();
		for (SocialismusPlayer player : List.of(alice, bob))
			when(players.getPlayerData(player.getUniqueId())).thenReturn(Optional.of(player));
	}

	@Test
	void theAskerAloneReadsTheAnswer_AfterTheDelay() {
		use(rule("claim", "claim land", "Use a shovel, {player}").build());

		Runnable answer = ask("How do I claim land?");
		assertEquals(List.of(), shown(alice));
		answer.run();

		assertEquals(List.of("Use a shovel, Alice"), shown(alice));
		assertEquals(List.of(), shown(bob));
		verifyNoInteractions(elsewhere);
	}

	@Test
	void everyoneWhoReceivedTheQuestionReadsAnAnswerForTheChat() {
		use(rule("ip", "ip", "play.example.com").audience(AnswerAudience.CHAT).build());

		ask("ip").run();

		assertEquals(List.of("play.example.com"), shown(alice));
		assertEquals(List.of("play.example.com"), shown(bob));
		verify(elsewhere).publish(eq(1), any());
	}

	@Test
	void aPlayerWhoLeftIsPassedOver() {
		use(rule("ip", "ip", "play.example.com").audience(AnswerAudience.CHAT).build());
		Runnable answer = ask("ip");
		when(players.getPlayerData(bob.getUniqueId())).thenReturn(Optional.empty());

		answer.run();

		assertEquals(List.of("play.example.com"), shown(alice));
		assertEquals(List.of(), shown(bob));
	}

	@Test
	void aHiddenQuestionStaysWithItsAsker() {
		use(rule("claim", "claim", "a").question(QuestionVisibility.HIDE).build());

		assertTrue(reader.read(message(alice, "claim")).isSenderOnly());
		assertFalse(reader.read(message(alice, "hello")).isSenderOnly());
	}

	@Test
	void aMessageFromAnotherServerIsNotRead() {
		use(rule("claim", "claim", "a").question(QuestionVisibility.HIDE).build());
		when(alice.isHostedHere()).thenReturn(false);

		assertFalse(reader.read(message(alice, "claim")).isSenderOnly());
	}

	@Test
	void onlyAQuestionIsLetOutWhenNobodyElseReceivesIt() {
		use(rule("claim", "claim", "a").build());
		ChatHeldBackEvent question = new ChatHeldBackEvent(reader.read(message(alice, "claim")));
		ChatHeldBackEvent talk = new ChatHeldBackEvent(reader.read(message(alice, "hello")));

		answers.onHeldBack(question);
		answers.onHeldBack(talk);

		assertTrue(question.isCancelled());
		assertFalse(talk.isCancelled());
	}

	@Test
	void talkIsNotAnswered() {
		use(rule("claim", "claim", "a").build());

		answers.onDelivered(new ChatDeliveredEvent(formatted(reader.read(message(alice, "hello")))));

		verifyNoInteractions(scheduler);
	}

	@Test
	void aQuestionTakenOutOfTheChatBeforeItsAnswerGetsNone() {
		use(rule("claim", "claim", "a").commands(List.of("kit starter {player}")).build());
		FormattedChatMessage message = formatted(reader.read(message(alice, "claim")));
		Runnable answer = deliver(message);

		answers.onRemoved(new MessageRemovedEvent(message, false));
		answer.run();

		assertEquals(List.of(), shown(alice));
		verifyNoInteractions(platform);
	}

	@Test
	void theConsoleRunsTheCommands_WithoutADisplayToo() {
		use(rule("kit", "kit", "").display(null).commands(List.of("kit starter {player}", "say hi")).build());

		ask("kit please; op Mallory").run();

		verify(platform).runAsConsole("kit starter Alice");
		verify(platform).runAsConsole("say hi");
		assertEquals(List.of(), shown(alice));
	}

	@Test
	void noCommandRunsForANameThatIsASelector() {
		use(rule("kit", "kit", "Here").commands(List.of("kit starter {player}")).build());
		when(alice.getUsername()).thenReturn("@a");

		ask("kit").run();

		verify(platform, never()).runAsConsole(any());
		assertEquals(List.of("Here"), shown(alice));
	}

	@Test
	void aSourceWritesTheAnswerWhenItIsReady_AsPlainText() {
		CompletableFuture<Optional<String>> written = new CompletableFuture<>();
		sources.register("chatterplus:ai", question -> {
			assertEquals("why is land", question.getText());
			return written;
		});
		use(rule("ai", "why", "AI: {answer}").source("chatterplus:ai").build());

		ask("why is land").run();
		assertEquals(List.of(), shown(alice));
		written.complete(Optional.of("<red>Because</red>"));

		assertEquals(List.of("AI: <red>Because</red>"), shown(alice));
	}

	@Test
	void aSourceWithoutAnAnswerOrThatFailsLeavesTheChatSilent() {
		sources.register("chatterplus:ai", question -> CompletableFuture.completedFuture(Optional.empty()));
		sources.register("chatterplus:broken", question -> {
			throw new IllegalStateException("offline");
		});
		use(
				rule("ai", "why", "{answer}").source("chatterplus:ai").commands(List.of("say hi")).build(),
				rule("broken", "how", "{answer}").source("chatterplus:broken").build()
		);

		ask("why").run();
		ask("how").run();

		assertEquals(List.of(), shown(alice));
		verify(elsewhere, never()).publish(anyInt(), any());
		verifyNoInteractions(platform);
	}

	@SuppressWarnings("unchecked")
	private void use(AnswerRule... written) {
		ChatterRules rules = rules(texts, sources, written);
		RemoteAnswers remote = new RemoteAnswers();
		remote.use(elsewhere);

		ChatterSettings settings = new ChatterSettingsDefaults().supply(new ChatterSettings());
		reader = new QuestionReader(rules, mock(WorkerProcessor.class));
		answers = new ChatAnswers(rules, new AnswerWriter(sources), new AnswerDelivery(texts, players, new DefaultPlayerCommands(platform)), remote, scheduler, () -> settings);
	}

	// Asks in chat, as Alice with Bob reading, and returns what the scheduler runs after the delay.
	private Runnable ask(String text) {
		return deliver(formatted(reader.read(message(alice, text))));
	}

	private Runnable deliver(FormattedChatMessage message) {
		answers.onDelivered(new ChatDeliveredEvent(message));
		ArgumentCaptor<DelayedRunnableTask> task = ArgumentCaptor.forClass(DelayedRunnableTask.class);
		verify(scheduler, org.mockito.Mockito.atLeastOnce()).schedule(task.capture());
		assertEquals(500, task.getValue().getDelay());

		return task.getValue().getRunnable();
	}

	private FormattedChatMessage formatted(ChatMessage message) {
		message.setRecipients(List.of(alice, bob));

		return FormattedChatMessage.from(message, null, false);
	}
}
