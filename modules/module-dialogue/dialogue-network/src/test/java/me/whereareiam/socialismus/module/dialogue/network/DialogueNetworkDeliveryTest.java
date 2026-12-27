package me.whereareiam.socialismus.module.dialogue.network;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.scheduler.DelayedRunnableTask;
import me.whereareiam.socialismus.module.dialogue.api.MessageDelivery;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.text.GeneratedDialogueMessages;
import me.whereareiam.socialismus.module.network.common.DefaultNetworkService;
import me.whereareiam.socialismus.service.Scheduler;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static me.whereareiam.socialismus.module.dialogue.network.TestNodes.player;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Private messages between the nodes of an in-memory network, each with a mocked local delivery.
 */
class DialogueNetworkDeliveryTest {
	private final TestNodes nodes = new TestNodes();
	private final SocialismusPlayer bob = player("Bob");
	private final Message message = Message.builder()
			.id(UUID.randomUUID().toString())
			.sender(Participant.of(player("Alice")))
			.recipient(Participant.of(bob))
			.content(Component.text("hello", NamedTextColor.GOLD))
			.timestamp(Instant.now())
			.exemptFromIgnore(true)
			.build();

	@Test
	void aMessageReachesTheNodeOfItsRecipientAsItWasSent() {
		Side lobby = side("lobby");
		Side survival = side("survival");
		Side creative = side("creative");
		survival.network.players().host(bob);
		when(survival.local.deliver(any())).thenReturn(Optional.of(new MessageOutcome.Delivered()));

		assertTrue(lobby.delivery.deliver(message).join());

		verify(survival.local).deliver(message);
		verifyNoInteractions(creative.local);
	}

	@Test
	void aMessageTheRecipientDidNotGetIsNotDelivered() {
		Side lobby = side("lobby");
		Side survival = side("survival");
		survival.network.players().host(bob);
		MessageOutcome refused = new MessageOutcome.Refused(new GeneratedDialogueMessages().messaging().failed());
		when(survival.local.deliver(any())).thenReturn(Optional.of(refused), Optional.empty());

		assertFalse(lobby.delivery.deliver(message).join());
		assertFalse(lobby.delivery.deliver(message.withId("another")).join());
	}

	@Test
	void aRecipientNoNodeHostsIsNotReached() {
		Side lobby = side("lobby");
		side("survival");

		assertFalse(lobby.delivery.deliver(message).join());
	}

	@Test
	void aNodeThatDoesNotAnswerInTimeDidNotDeliver() {
		Side lobby = side("lobby");
		nodes.node("survival").players().host(bob);

		CompletableFuture<Boolean> answer = lobby.delivery.deliver(message);
		assertFalse(answer.isDone());
		ArgumentCaptor<DelayedRunnableTask> timeout = ArgumentCaptor.forClass(DelayedRunnableTask.class);
		verify(lobby.scheduler).schedule(timeout.capture());
		timeout.getValue().getRunnable().run();

		assertFalse(answer.join());
	}

	@Test
	void nothingIsAwaitedOnceItIsClosed() {
		Side lobby = side("lobby");
		nodes.node("survival").players().host(bob);
		CompletableFuture<Boolean> answer = lobby.delivery.deliver(message);

		lobby.delivery.close();

		assertFalse(answer.join());
	}

	private Side side(String name) {
		DefaultNetworkService network = nodes.node(name);
		MessageDelivery local = mock(MessageDelivery.class);
		Scheduler scheduler = mock(Scheduler.class);

		return new Side(network, new DialogueNetworkDelivery(network, local, scheduler, () -> Duration.ofSeconds(3)), local, scheduler);
	}

	private record Side(DefaultNetworkService network, DialogueNetworkDelivery delivery, MessageDelivery local, Scheduler scheduler) {
	}
}
