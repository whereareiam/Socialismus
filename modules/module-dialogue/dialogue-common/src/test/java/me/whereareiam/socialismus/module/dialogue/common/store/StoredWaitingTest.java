package me.whereareiam.socialismus.module.dialogue.common.store;

import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.common.TestDataBuilder;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogue;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StoredWaitingTest {
	private static final Instant SENT = Instant.parse("2026-01-01T10:00:00Z");

	private final StoredWaiting waiting = new StoredWaiting(TestDialogue.stores());

	@Test
	void keepsMessagesAsTheyWereWrittenTheOldestFirst() {
		Message later = TestDataBuilder.message("Alice", "Bob").timestamp(SENT.plusSeconds(1)).build();
		Message first = TestDataBuilder.message("Carol", "Bob")
				.timestamp(SENT)
				.content(Component.text("hi", NamedTextColor.GOLD))
				.exemptFromIgnore(true)
				.build();
		waiting.add(later, Duration.ofHours(1));
		waiting.add(first, Duration.ofHours(1));

		assertEquals(List.of(first, later), waiting.of(first.getRecipient().getUniqueId()));
		assertTrue(waiting.of(first.getSender().getUniqueId()).isEmpty());
	}

	@Test
	void forgetsARemovedOne() {
		Message message = TestDataBuilder.message("Alice", "Bob").build();
		waiting.add(message, Duration.ofHours(1));

		waiting.remove(message);

		assertTrue(waiting.of(message.getRecipient().getUniqueId()).isEmpty());
	}
}
