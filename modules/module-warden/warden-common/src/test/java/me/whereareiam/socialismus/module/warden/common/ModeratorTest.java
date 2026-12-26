package me.whereareiam.socialismus.module.warden.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import me.whereareiam.socialismus.model.chat.history.HistorySelection;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.condition.Recordings;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.warden.api.check.Check;
import me.whereareiam.socialismus.module.warden.api.check.Detection;
import me.whereareiam.socialismus.module.warden.api.check.Detector;
import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionaries;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.WritingPlace;
import me.whereareiam.socialismus.writing.Written;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static me.whereareiam.socialismus.module.warden.common.TestWarden.told;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * What happens to the texts players write, with rules as an admin writes them.
 */
class ModeratorTest {
	private static final String INSULTS = "{ id: insults, disguised: true, entries: [badword] }";
	private static final String SLURS = "{ id: slurs, entries: [worse] }";
	private static final String CENSORED = """
			  - id: insults
			    check: { words: { in: [insults] } }
			    reaction: { outcome: censor }
			""";

	private final TestWarden warden = new TestWarden().dictionaries(INSULTS, SLURS);
	private final SocialismusPlayer alice = warden.player("Alice");
	private final SocialismusPlayer staff = warden.player("Staff", "socialismus.warden.staff");

	@Test
	void aRefusedTextIsNotSent_AndItsWriterReadsWardensOwnWordsWithoutOthers() {
		warden.rules("""
				rules:
				  - id: slurs
				    check: { words: { in: [slurs] } }
				""");

		assertFalse(warden.writes(alice, "hello there").isRefused());
		assertTrue(warden.writes(alice, "you are worse").isRefused());
		assertEquals(List.of("Your message was not sent, because it breaks the rules."), told(alice));
		assertEquals(List.of(), told(staff));
	}

	@Test
	void theWriterReadsTheWordsOfTheRule_AndNothingWhenTheyAreEmpty() {
		warden.rules("""
				rules:
				  - id: slurs
				    check: { words: { in: [slurs] } }
				    reaction: { notify: { sender: "No {rule}, {player}!" } }
				  - id: links
				    check: links
				    reaction: { notify: { sender: "" } }
				""");

		warden.writes(alice, "worse");
		assertTrue(warden.writes(alice, "https://example.org").isRefused());

		assertEquals(List.of("No slurs, Alice!"), told(alice));
	}

	@Test
	void aCensoredTextIsSentWithoutItsWords() {
		warden.rules("rules:\n" + CENSORED);

		Writing writing = warden.writes(alice, "you b.a.d.w.o.r.d, really a BADWORD");

		assertFalse(writing.isRefused());
		assertEquals("you ***, really a ***", writing.text());
		assertEquals(List.of(), told(alice));
	}

	@Test
	void aPartTheClientWordsItselfCannotBeCensored_SoTheTextIsRefused() {
		warden.dictionaries("{ id: insults, entries: [item.badword] }").rules("rules:\n" + CENSORED);
		ChatMessage message = warden.message(alice, "global", "");
		message.setContent(Component.text("look ").append(Component.translatable("item.badword")));

		assertTrue(warden.writes(message).isRefused());
	}

	@Test
	void theStrictestOutcomeWins_AndTheStaffGetsOneNoticeOfEveryRule() {
		warden.rules("rules:\n" + CENSORED + """
				  - id: slurs
				    check: { words: { in: [slurs] } }
				    reaction:
				      outcome: refuse
				      notify: { staff: "{@warden.staff-notice}" }
				      commands: ["mute {player} {rule}"]
				  - id: watched
				    check: links
				    reaction:
				      outcome: allow
				      notify: { staff: "{@warden.staff-notice}" }
				      commands: ["note {player} {rule}"]
				""");

		assertTrue(warden.writes(alice, "badword worse https://example.org").isRefused());

		assertEquals(List.of("Alice broke insults, slurs, watched in chat global: badword worse https://example.org"), told(staff));
		verify(warden.platform).runAsConsole("mute Alice slurs");
		verify(warden.platform).runAsConsole("note Alice watched");
	}

	@Test
	void anAllowedTextIsSentAsItIs_AndTheStaffReadsWhatWasWrittenBeforeItWasCensored() {
		warden.rules("rules:\n" + CENSORED.replace("outcome: censor", "outcome: censor, notify: { staff: \"{player}: {message}\" }"));

		assertEquals("a ***", warden.writes(alice, "a badword").text());
		assertEquals(List.of("Alice: a badword"), told(staff));
	}

	@Test
	void theStaffDoesNotReadWhatWasWrittenInAConfidentialPlace() {
		warden.rules("""
				rules:
				  - id: slurs
				    check: { words: { in: [slurs] } }
				    reaction: { notify: { staff: "{@warden.staff-notice}" } }
				""");
		WritingPlace<Written> place = WritingPlace.of("dialogue:private", Written.class).confidential();

		assertTrue(warden.writings.process(place, written("worse")).isRefused());

		assertEquals(List.of("Alice broke slurs in dialogue:private: (not shown, it is private)"), told(staff));
	}

	@Test
	void theStaffDoesNotReadAConfidentialChatMessage() {
		warden.rules("rules:\n" + CENSORED.replace("outcome: censor", "outcome: censor, notify: { staff: \"{@warden.staff-notice}\" }"));
		ChatMessage message = warden.message(alice, "rooms", "a badword");
		message.setConfidential(true);

		warden.writes(message);

		assertTrue(told(staff).getFirst().endsWith("in chat rooms: (not shown, it is private)"), told(staff)::toString);
	}

	@Test
	void aRuleLooksOnlyWhereItSays() {
		warden.rules("""
				rules:
				  - id: slurs
				    check: { words: { in: [slurs] } }
				    places:
				      - chat: [global, local]
				      - bubbler:bubble
				""");

		assertTrue(warden.writes(warden.message(alice, "local", "worse")).isRefused());
		assertFalse(warden.writes(warden.message(alice, "trade", "worse")).isRefused());
		assertTrue(warden.writings.process(WritingPlace.of("bubbler:bubble", Written.class), written("worse")).isRefused());
		assertFalse(warden.writings.process(WritingPlace.of("dialogue:private", Written.class), written("worse")).isRefused());
		verify(warden.log).warn(contains("names the place"), any(), any());
	}

	@Test
	void theBypassHoldsForEveryRule_AndARulesOwnConditionsOnlyForIt() {
		warden.rules("""
				rules:
				  - id: slurs
				    check: { words: { in: [slurs] } }
				  - id: links
				    check: links
				    requires: [{ not: { permission: links.allowed } }]
				""");
		SocialismusPlayer admin = warden.player("Admin", "socialismus.warden.bypass");
		SocialismusPlayer trader = warden.player("Trader", "links.allowed");

		assertFalse(warden.writes(admin, "worse https://example.org").isRefused());
		assertFalse(warden.writes(trader, "https://example.org").isRefused());
		assertTrue(warden.writes(trader, "worse").isRefused());
		assertTrue(warden.writes(alice, "https://example.org").isRefused());
	}

	@Test
	void theReactionGetsStricterWithTheOffencesOfAPlayer_AndForgetsThem() {
		warden.rules("""
				rules:
				  - id: slurs
				    check: { words: { in: [slurs] } }
				    reaction: { notify: { sender: "one" } }
				    escalation:
				      - { offences: 2, within: 1h, reaction: { notify: { sender: "two" }, commands: ["mute {player} 10m"] } }
				      - { offences: 4, within: 1d, reaction: { notify: { sender: "four" }, commands: ["ban {player}"] } }
				""");

		warden.writes(alice, "worse");
		warden.writes(warden.player("Bob"), "worse");
		assertEquals(List.of("one"), told(alice));

		warden.writes(alice, "worse");
		warden.later(Duration.ofHours(2));
		warden.writes(alice, "worse");
		warden.writes(alice, "worse");
		assertEquals(List.of("one", "two", "one", "four"), told(alice));
		verify(warden.platform, times(1)).runAsConsole("mute Alice 10m");
		verify(warden.platform, times(1)).runAsConsole("ban Alice");

		warden.offences.forgive("alice");
		warden.writes(alice, "worse");
		assertEquals("one", told(alice).getLast());
	}

	@Test
	void aLateAnswerTakesTheMessageOutOfTheChatOnceItWasSent() {
		CompletableFuture<Detection> answer = new CompletableFuture<>();
		warden.checks.register("plus:toxicity", check(writing -> Detection.later(answer)));
		warden.rules("""
				rules:
				  - id: toxic
				    check: { "plus:toxicity": { above: 0.8 } }
				    reaction: { notify: { staff: "{player}: {message}" } }
				""");
		when(warden.history.remove(any())).thenReturn(1);
		ChatMessage message = warden.message(alice, "global", "you smell");

		assertFalse(warden.writes(message).isRefused());
		answer.complete(Detection.found());
		assertEquals(List.of(), told(staff));

		Recordings.of(message).record();
		verify(warden.history).remove(HistorySelection.message(message.getId()));
		assertEquals(List.of("Your message was removed, because it breaks the rules."), told(alice));
		assertEquals(List.of("Alice: you smell"), told(staff));
		assertEquals(1, warden.offences.find("Alice").orElseThrow().getRules().get("toxic").size());
	}

	@Test
	void aLateAnswerThatFailsChangesNothing() {
		CompletableFuture<Detection> answer = new CompletableFuture<>();
		warden.checks.register("plus:toxicity", check(writing -> Detection.later(answer)));
		warden.rules("rules: [{ id: toxic, check: { \"plus:toxicity\": { above: 0.8 } } }]");
		ChatMessage message = warden.message(alice, "global", "you smell");

		warden.writes(message);
		Recordings.of(message).record();
		answer.completeExceptionally(new IllegalStateException("the service is down"));

		verify(warden.history, never()).remove(any());
		assertEquals(List.of(), told(alice));
	}

	@Test
	void aTextIsRefusedWhenACheckFails() {
		warden.checks.register("plus:broken", check(writing -> {
			throw new IllegalStateException("no idea");
		}));
		warden.rules("rules: [{ id: broken, check: { \"plus:broken\": { above: 1 } } }]");

		assertTrue(warden.writes(alice, "hello").isRefused());
	}

	private static Check<Above> check(Detector detector) {
		return new Check<>() {
			@Override
			public @NotNull Class<Above> settings() {
				return Above.class;
			}

			@Override
			public @NotNull Detector prepare(@NotNull Above settings, @NotNull Dictionaries dictionaries) {
				return detector;
			}
		};
	}

	private Written written(String text) {
		Written written = mock(Written.class);
		when(written.getSender()).thenReturn(alice);
		when(written.getContent()).thenReturn(Component.text(text));

		return written;
	}

	private record Above(@JsonProperty("above") double above) {
	}
}
