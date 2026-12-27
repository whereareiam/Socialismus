package me.whereareiam.socialismus.module.dialogue.common.store;

import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.Conversation;
import me.whereareiam.socialismus.module.dialogue.common.TestDataBuilder;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogue;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StoredConversationsTest {
	private static final Instant SENT = Instant.parse("2026-01-01T10:00:00Z");

	private final StoredConversations conversations = new StoredConversations(TestDialogue.stores());
	private final Participant alice = TestDataBuilder.participant("Alice");
	private final Participant bob = TestDataBuilder.participant("Bob");
	private final Conversation conversation = new Conversation(alice, bob, SENT).openedBy(bob.getUniqueId(), SENT.plusSeconds(5));

	@Test
	void keepsAConversationAsItWasSaved() {
		conversations.save(conversation, Duration.ofHours(1));

		assertEquals(conversation, conversations.find(conversation.key()).orElseThrow());
		assertEquals(List.of(conversation), conversations.of(alice.getUniqueId()));
		assertEquals(List.of(conversation), conversations.of(bob.getUniqueId()));
		assertTrue(conversations.of(TestDataBuilder.participant("Carol").getUniqueId()).isEmpty());
	}

	@Test
	void forgetsADeletedOne() {
		conversations.save(conversation, Duration.ofHours(1));
		conversations.delete(conversation.key());

		assertTrue(conversations.find(conversation.key()).isEmpty());
	}
}
