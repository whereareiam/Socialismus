package me.whereareiam.socialismus.module.dialogue.common.store;

import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.common.TestDataBuilder;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogue;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StoredParticipantsTest {
	private final StoredParticipants participants = new StoredParticipants(TestDialogue.stores());
	private final Participant bob = TestDataBuilder.participant("Bob");

	@Test
	void findsAPlayerByAnyCasingOfTheirName() {
		participants.remember(bob);

		assertEquals(Optional.of("Bob"), participants.find("bOB").map(Participant::getName));
		assertEquals(Optional.empty(), participants.find("Alice"));
	}

	@Test
	void aRenamedPlayerIsNoLongerFoundUnderTheirOldName() {
		participants.remember(bob);
		participants.remember(new Participant(bob.getUniqueId(), "Robert"));

		assertEquals(Optional.empty(), participants.find("Bob"));
		assertEquals(Optional.of(bob), participants.find("Robert"));
		assertEquals("Robert", participants.find(bob.getUniqueId()).orElseThrow().getName());
	}

	@Test
	void aNameBelongsToWhoWasLastSeenWithIt() {
		Participant taker = new Participant(UUID.randomUUID(), "Bob");
		participants.remember(bob);
		participants.remember(taker);

		assertEquals(Optional.of(taker), participants.find("Bob"));
	}
}
