package me.whereareiam.socialismus.module.dialogue.common.store;

import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.common.TestDataBuilder;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StoredIgnoresTest {
	private final StoredIgnores ignores = new StoredIgnores(TestDialogue.stores());
	private final UUID alice = TestDataBuilder.participant("Alice").getUniqueId();
	private final Participant bob = TestDataBuilder.participant("Bob");
	private final Participant carol = TestDataBuilder.participant("Carol");

	@Test
	void listsThemInTheOrderTheyWereIgnored() throws InterruptedException {
		assertTrue(ignores.ignore(alice, carol));
		Thread.sleep(2);
		assertTrue(ignores.ignore(alice, bob));
		assertFalse(ignores.ignore(alice, bob));

		assertEquals(List.of(carol, bob), ignores.ignored(alice));
		assertTrue(ignores.ignored(bob.getUniqueId()).isEmpty());
	}

	@Test
	void stopsIgnoring() {
		ignores.ignore(alice, bob);

		assertTrue(ignores.unignore(alice, bob.getUniqueId()));
		assertFalse(ignores.unignore(alice, bob.getUniqueId()));
		assertFalse(ignores.ignores(alice, bob.getUniqueId()));
	}
}
