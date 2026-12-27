package me.whereareiam.socialismus.module.dialogue.common.unread;

import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.MessageControlService;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogue;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.eventually;
import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.shown;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class UnreadMessagesTest {
	@TempDir
	private Path folder;
	private TestDialogue dialogue;

	@BeforeEach
	void setUp() {
		dialogue = new TestDialogue(folder);
	}

	@Test
	void openingShowsThemInTheirOrderOnceAndLeavesOthersWaiting() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer carol = dialogue.joins("Carol");
		dialogue.quits(dialogue.joins("Bob"));
		dialogue.service().send(alice, "Bob", "one");
		dialogue.service().send(carol, "Bob", "other");
		dialogue.service().send(alice, "Bob", "two");
		SocialismusPlayer bob = dialogue.joins("Bob");

		dialogue.service().open(bob, "alice");
		dialogue.service().open(bob, "alice");
		dialogue.service().showUnread(bob);

		assertEquals("PM | Alice -> Bob: one just now", shown(bob).get(0));
		assertEquals("PM | Alice -> Bob: two just now", shown(bob).get(1));
		assertTrue(shown(bob).get(2).contains("no unread messages from alice"));
		assertEquals("PM | 1 unread from Carol 1", shown(bob).get(3));
	}

	@Test
	void aRenamedPlayerKeepsTheirMessagesAndWhoTookTheNameNeverReadsThem() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.quits(bob);
		dialogue.service().send(alice, "Bob", "secret");

		SocialismusPlayer taker = dialogue.joins(UUID.randomUUID(), "Bob");
		SocialismusPlayer renamed = dialogue.joins(bob.getUniqueId(), "Robert");
		dialogue.later();

		assertTrue(shown(taker).isEmpty());
		assertEquals(List.of("PM | 1 unread from Alice 1"), shown(renamed));
		dialogue.service().open(renamed, "Alice");
		assertEquals("PM | Alice -> Robert: secret just now", shown(renamed).getLast());
	}

	@Test
	void theSenderIsNamedAsTheyAreCalledNow() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		dialogue.quits(dialogue.joins("Bob"));
		dialogue.service().send(alice, "Bob", "hello");
		dialogue.quits(alice);
		dialogue.quits(dialogue.joins(alice.getUniqueId(), "Alicia"));
		SocialismusPlayer bob = dialogue.joins("Bob");

		dialogue.service().showUnread(bob);

		assertEquals(List.of("PM | 1 unread from Alicia 1"), shown(bob));
	}

	@Test
	void theMessagesOfSomeoneIgnoredSinceDoNotCount() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		dialogue.quits(dialogue.joins("Bob"));
		dialogue.service().send(alice, "Bob", "hello");
		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.get(MessageControlService.class).ignore(bob, "Alice");

		dialogue.later();

		assertTrue(dialogue.service().unread(bob).join().isEmpty());
		assertEquals(1, shown(bob).size());
	}

	@Test
	void nothingWaitsForWhoIgnoresTheSender() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.get(MessageControlService.class).ignore(bob, "Alice");
		dialogue.quits(bob);

		dialogue.service().send(alice, "Bob", "hello");

		assertEquals(1, shown(alice).size());
		dialogue.get(MessageControlService.class).ignore(bob, "Alice");
		assertTrue(dialogue.service().unread(bob).join().isEmpty());
	}

	@Test
	void whatMayNotReachThePlayerWhereTheyAreKeepsWaiting() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		dialogue.quits(dialogue.joins("Bob"));
		dialogue.service().send(alice, "Bob", "hello");
		dialogue.settings().getMessaging().setReaches(ConditionLists.permission("receive"));
		dialogue.get(DialogueConditions.class).bind();

		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.later();
		assertTrue(shown(bob).isEmpty());
		dialogue.quits(bob);

		SocialismusPlayer allowed = dialogue.joins("Bob", "receive");
		dialogue.later();
		assertEquals(List.of("PM | 1 unread from Alice 1"), shown(allowed));
	}

	@Test
	void staffWhoWatchReadAMessageOnceItsRecipientDoes() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer staff = dialogue.joins("Staff");
		dialogue.quits(dialogue.joins("Bob"));
		when(dialogue.spying().watching(eq("messages"), any())).thenReturn(List.of(staff));

		dialogue.service().send(alice, "Bob", "hello");
		assertTrue(shown(staff).isEmpty());
		dialogue.service().open(dialogue.joins("Bob"), "Alice");

		eventually(() -> !shown(staff).isEmpty());
		assertTrue(shown(staff).getFirst().contains("hello"));
	}
}
