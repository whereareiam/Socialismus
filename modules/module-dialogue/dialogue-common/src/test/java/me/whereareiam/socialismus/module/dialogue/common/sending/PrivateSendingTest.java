package me.whereareiam.socialismus.module.dialogue.common.sending;

import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.WrittenMessage;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogue;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.WritingHandler;
import me.whereareiam.socialismus.writing.type.WritingStep;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.shown;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class PrivateSendingTest {
	@TempDir
	private Path folder;
	private TestDialogue dialogue;

	@BeforeEach
	void setUp() {
		dialogue = new TestDialogue(folder);
	}

	@Test
	void aRecipientWhoIsOnlineReadsItAtOnce() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");

		dialogue.service().send(alice, "bob", "hello");

		assertEquals(List.of("PM | Alice -> Bob: hello"), shown(bob));
		assertEquals(List.of("PM | Alice -> Bob: hello"), shown(alice));
	}

	@Test
	void aMessageToAKnownPlayerWhoIsAwayWaitsAndTheSenderIsTold() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		dialogue.quits(dialogue.joins("Bob"));

		dialogue.service().send(alice, "bob", "hello");

		assertEquals(2, shown(alice).size());
		assertEquals("PM | Alice -> Bob: hello", shown(alice).getFirst());
		assertTrue(shown(alice).getLast().contains("Bob is not online and can read your message when they return."));
	}

	@Test
	void anUnknownNameIsRefusedAsUnknown() {
		SocialismusPlayer alice = dialogue.joins("Alice");

		dialogue.service().send(alice, "Nobody", "hello");

		assertEquals(1, shown(alice).size());
		assertTrue(shown(alice).getFirst().contains("Recipient not found"));
	}

	@Test
	void withOfflineMessagesOffTheSenderIsToldTheRecipientIsNotOnline() {
		dialogue.settings().getMessaging().getOffline().setEnabled(false);
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.quits(bob);

		dialogue.service().send(alice, "Bob", "hello");

		assertEquals(1, shown(alice).size());
		assertTrue(shown(alice).getFirst().endsWith("Bob is not online."));
	}

	@Test
	void aRecipientHiddenFromTheSenderLooksAwayAndReadsItLater() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		when(alice.canSee(bob)).thenReturn(false);

		dialogue.service().send(alice, "Bob", "hello");

		assertTrue(shown(alice).getLast().contains("Bob is not online"));
		assertTrue(shown(bob).isEmpty());
		dialogue.service().open(bob, "Alice");
		assertEquals(List.of("PM | Alice -> Bob: hello just now"), shown(bob));
	}

	@Test
	void nobodyWritesToThemselves() {
		SocialismusPlayer alice = dialogue.joins("Alice");

		dialogue.service().send(alice, "alice", "hello");

		assertEquals(1, shown(alice).size());
		assertFalse(shown(alice).getFirst().contains("hello"));
	}

	@Test
	void whoMayNotWriteReachesNobodyEvenWhileTheyAreAway() {
		dialogue.settings().getMessaging().setRequires(ConditionLists.permission("write"));
		dialogue.get(DialogueConditions.class).bind();
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer carol = dialogue.joins("Carol", "write");
		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.quits(bob);

		dialogue.service().send(alice, "Bob", "from Alice");
		dialogue.service().send(carol, "Bob", "from Carol");
		SocialismusPlayer back = dialogue.joins("Bob");
		dialogue.later();

		assertEquals(List.of("PM | 1 unread from Carol 1"), shown(back));
	}

	@Test
	void aTextAHandlerRefusesIsNotSent() {
		dialogue.writings().add(new WritingHandler() {
			@Override
			public @NotNull WritingStep step() {
				return WritingStep.MODERATE;
			}

			@Override
			public void handle(@NotNull Writing writing) {
				if (writing.in(WrittenMessage.PLACE).isPresent()) writing.refuse();
			}
		});
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");

		dialogue.service().send(alice, "Bob", "hello");

		assertTrue(shown(alice).isEmpty());
		assertTrue(shown(bob).isEmpty());
	}

	@Test
	void writingBackShowsWhatStillWaitedAndReadsIt() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		dialogue.quits(dialogue.joins("Bob"));
		dialogue.service().send(alice, "Bob", "are you there?");
		SocialismusPlayer bob = dialogue.joins("Bob");

		dialogue.service().send(bob, "Alice", "now I am");

		assertEquals(List.of("PM | Alice -> Bob: are you there? just now", "PM | Bob -> Alice: now I am"), shown(bob));
		assertTrue(dialogue.service().unread(bob).join().isEmpty());
	}
}
