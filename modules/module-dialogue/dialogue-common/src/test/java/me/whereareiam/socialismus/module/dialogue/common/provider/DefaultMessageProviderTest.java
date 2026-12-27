package me.whereareiam.socialismus.module.dialogue.common.provider;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.common.TestDataBuilder;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogue;
import me.whereareiam.socialismus.module.dialogue.common.delivery.RemoteDeliveries;
import me.whereareiam.socialismus.module.dialogue.common.delivery.RemoteDelivery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.shown;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DefaultMessageProviderTest {
	@TempDir
	private Path folder;
	private TestDialogue dialogue;

	@BeforeEach
	void setUp() {
		dialogue = new TestDialogue(folder);
	}

	@Test
	void takesAMessageFromSomeoneWhoIsNoPlayerHere() {
		SocialismusPlayer bob = dialogue.joins("Bob");

		MessageOutcome outcome = dialogue.service().accept(TestDataBuilder.message("Website", "Bob").build()).join();

		assertEquals(new MessageOutcome.Delivered(), outcome);
		assertEquals(List.of("PM | Website -> Bob: Test message"), shown(bob));
	}

	@Test
	void keepsWhatNoOtherServerDelivered() {
		RemoteDelivery remote = mock(RemoteDelivery.class);
		dialogue.get(RemoteDeliveries.class).use(remote);
		Message first = TestDataBuilder.message("Alice", "Bob").build();
		Message second = TestDataBuilder.message("Alice", "Bob").build();
		when(remote.deliver(first)).thenReturn(CompletableFuture.completedFuture(true));
		when(remote.deliver(second)).thenReturn(CompletableFuture.completedFuture(false));

		assertEquals(new MessageOutcome.Delivered(), dialogue.service().accept(first).join());
		assertEquals(new MessageOutcome.Waiting(), dialogue.service().accept(second).join());

		assertEquals(List.of(second), waitingFor("Bob"));
	}

	@Test
	void refusesMoreThanMayWait() {
		dialogue.settings().getMessaging().getOffline().setMaxPerSender(2);
		dialogue.settings().getMessaging().getOffline().setMaxMessages(3);

		assertInstanceOf(MessageOutcome.Waiting.class, from("Alice"));
		assertInstanceOf(MessageOutcome.Waiting.class, from("Alice"));
		assertInstanceOf(MessageOutcome.Refused.class, from("Alice"));
		assertInstanceOf(MessageOutcome.Waiting.class, from("Carol"));
		assertInstanceOf(MessageOutcome.Refused.class, from("Dave"));
		assertEquals(3, waitingFor("Bob").size());
	}

	@Test
	void dropsWhatWaitedTooLong() throws InterruptedException {
		dialogue.settings().getMessaging().getOffline().setMaxAge(Duration.ofMillis(50));
		from("Alice");
		assertEquals(1, waitingFor("Bob").size());

		Thread.sleep(80);

		assertTrue(waitingFor("Bob").isEmpty());
	}

	@Test
	void keepsOnlyTheMostRecentConversations() {
		dialogue.settings().getMessaging().getConversations().setMaxConversations(1);
		Instant now = Instant.now();
		dialogue.service().accept(TestDataBuilder.message("Alice", "Bob").timestamp(now).build()).join();
		dialogue.service().accept(TestDataBuilder.message("Alice", "Carol").timestamp(now.plusSeconds(1)).build()).join();

		UUID alice = TestDataBuilder.participant("Alice").getUniqueId();

		assertEquals(List.of(TestDataBuilder.participant("Carol")), dialogue.get(DefaultMessageProvider.class).conversations(alice).join()
				.stream()
				.map(conversation -> conversation.partnerOf(alice))
				.toList());
	}

	private MessageOutcome from(String sender) {
		return dialogue.service().accept(TestDataBuilder.message(sender, "Bob").build()).join();
	}

	private List<Message> waitingFor(String name) {
		return dialogue.get(DefaultMessageProvider.class).unread(TestDataBuilder.participant(name).getUniqueId()).join();
	}
}
