package me.whereareiam.socialismus.module.dialogue.api.model.conversation;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class ConversationKeyTest {
	private final UUID alice = new UUID(0, 1);
	private final UUID bob = new UUID(0, 2);

	@Test
	void isTheSameWhicheverParticipantComesFirst() {
		assertEquals(ConversationKey.of(alice, bob), ConversationKey.of(bob, alice));
		assertEquals(ConversationKey.of(alice, bob).toString(), ConversationKey.of(bob, alice).toString());
	}

	@Test
	void differsForAnotherParticipant() {
		assertNotEquals(ConversationKey.of(alice, bob), ConversationKey.of(alice, new UUID(0, 3)));
	}

	@Test
	void readsAsBothUniqueIds() {
		assertEquals(alice + "/" + bob, ConversationKey.of(bob, alice).toString());
	}
}
