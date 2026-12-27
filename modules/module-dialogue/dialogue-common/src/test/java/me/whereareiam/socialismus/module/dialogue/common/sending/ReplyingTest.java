package me.whereareiam.socialismus.module.dialogue.common.sending;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.shown;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReplyingTest {
	@TempDir
	private Path folder;
	private TestDialogue dialogue;

	@BeforeEach
	void setUp() {
		dialogue = new TestDialogue(folder);
	}

	@Test
	void answersWhoWroteLast() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		SocialismusPlayer carol = dialogue.joins("Carol");
		dialogue.service().send(alice, "Bob", "one");
		dialogue.service().send(carol, "Bob", "two");

		dialogue.service().reply(bob, "thanks");

		assertEquals("PM | Bob -> Carol: thanks", shown(carol).getLast());
	}

	@Test
	void answersWhoseMessagesWereOpenedLast() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer carol = dialogue.joins("Carol");
		dialogue.quits(dialogue.joins("Bob"));
		dialogue.service().send(alice, "Bob", "one");
		dialogue.service().send(carol, "Bob", "two");
		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.service().open(bob, "Alice");

		dialogue.service().reply(bob, "thanks");

		assertEquals("PM | Bob -> Alice: thanks", shown(alice).getLast());
	}

	@Test
	void followsAPartnerWhoRenamedAndNeverWhoTookTheirName() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.service().send(bob, "Alice", "hi");
		dialogue.quits(bob);
		SocialismusPlayer renamed = dialogue.joins(bob.getUniqueId(), "Robert");
		SocialismusPlayer taker = dialogue.joins(UUID.randomUUID(), "Bob");

		dialogue.service().reply(alice, "hello");

		assertEquals(List.of("PM | Alice -> Robert: hello"), shown(renamed));
		assertTrue(shown(taker).isEmpty());
	}

	@Test
	void withoutAConversationThePlayerIsTold() {
		SocialismusPlayer alice = dialogue.joins("Alice");

		dialogue.service().reply(alice, "hello");

		assertEquals(1, shown(alice).size());
	}

	@Test
	void aConversationOlderThanTheTimeoutIsNotAnsweredButListed() {
		dialogue.settings().getMessaging().getReply().setTimeout(Duration.ofSeconds(-1));
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.service().send(bob, "Alice", "hi");

		dialogue.service().reply(alice, "hello");

		assertTrue(shown(alice).getLast().contains("Bob"));
		assertEquals(1, shown(bob).size());
	}
}
