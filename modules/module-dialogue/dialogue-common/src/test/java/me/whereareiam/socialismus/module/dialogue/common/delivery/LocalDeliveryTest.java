package me.whereareiam.socialismus.module.dialogue.common.delivery;

import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.MessageControlService;
import me.whereareiam.socialismus.module.dialogue.api.event.DialogueDeliveredEvent;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.common.TestDataBuilder;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.eventually;
import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.shown;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalDeliveryTest {
	@TempDir
	private Path folder;
	private TestDialogue dialogue;

	@BeforeEach
	void setUp() {
		dialogue = new TestDialogue(folder);
	}

	@Test
	void showsAMessageOnlyToItsRecipientAndAnnouncesIt() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		Deliveries deliveries = new Deliveries();
		dialogue.events().register(deliveries);
		Message message = TestDataBuilder.message("Alice", "Bob").build();

		assertEquals(Optional.of(new MessageOutcome.Delivered()), delivery().deliver(message));

		assertEquals(List.of("PM | Alice -> Bob: Test message"), shown(bob));
		assertTrue(shown(alice).isEmpty());
		eventually(() -> !deliveries.messages.isEmpty());
		assertEquals(List.of(message), deliveries.messages);
	}

	@Test
	void leavesARecipientWhoIsNotHere() {
		assertEquals(Optional.empty(), delivery().deliver(TestDataBuilder.message("Alice", "Bob").build()));
	}

	@Test
	void refusesWhenTheRecipientTurnedMessagesOffUnlessTheSenderBypassesIt() {
		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.get(MessageControlService.class).toggleMessages(bob);

		assertRefused(TestDataBuilder.message("Alice", "Bob").build());
		assertEquals(Optional.of(new MessageOutcome.Delivered()),
				delivery().deliver(TestDataBuilder.message("Alice", "Bob").bypassesToggle(true).build()));
	}

	@Test
	void refusesWhenTheRecipientIgnoresTheSenderUnlessTheyAreExempt() {
		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.joins("Alice");
		dialogue.get(MessageControlService.class).ignore(bob, "Alice");

		assertRefused(TestDataBuilder.message("Alice", "Bob").build());
		assertEquals(Optional.of(new MessageOutcome.Delivered()),
				delivery().deliver(TestDataBuilder.message("Alice", "Bob").exemptFromIgnore(true).build()));
	}

	private void assertRefused(Message message) {
		assertInstanceOf(MessageOutcome.Refused.class, delivery().deliver(message).orElseThrow());
	}

	private LocalDelivery delivery() {
		return dialogue.get(LocalDelivery.class);
	}

	public static final class Deliveries implements EventListener {
		private final List<Message> messages = new CopyOnWriteArrayList<>();

		@SocialisticEvent
		public void onDelivered(DialogueDeliveredEvent event) {
			messages.add(event.getMessage());
		}
	}
}
