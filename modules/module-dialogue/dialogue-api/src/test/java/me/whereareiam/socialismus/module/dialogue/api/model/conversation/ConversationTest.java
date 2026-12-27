package me.whereareiam.socialismus.module.dialogue.api.model.conversation;

import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConversationTest {
	private static final Instant SENT = Instant.parse("2026-01-01T10:00:00Z");

	private final Participant alice = new Participant(new UUID(0, 1), "Alice");
	private final Participant bob = new Participant(new UUID(0, 2), "Bob");
	private final Conversation conversation = new Conversation(alice, bob, SENT);

	@Test
	void thePartnerIsTheOtherParticipant() {
		assertEquals(bob, conversation.partnerOf(alice.getUniqueId()));
		assertEquals(alice, conversation.partnerOf(bob.getUniqueId()));
	}

	@Test
	void readingItMakesItRecentForTheReaderAlone() {
		Instant later = SENT.plusSeconds(60);

		Conversation opened = conversation.openedBy(bob.getUniqueId(), later);

		assertEquals(later, opened.activeFor(bob.getUniqueId()));
		assertEquals(SENT, opened.activeFor(alice.getUniqueId()));
	}

	@Test
	void aLaterMessageMakesItRecentForBoth() {
		Instant later = SENT.plusSeconds(60);

		Conversation active = conversation.openedBy(bob.getUniqueId(), SENT.plusSeconds(1)).active(later);

		assertEquals(later, active.activeFor(alice.getUniqueId()));
		assertEquals(later, active.activeFor(bob.getUniqueId()));
	}
}
