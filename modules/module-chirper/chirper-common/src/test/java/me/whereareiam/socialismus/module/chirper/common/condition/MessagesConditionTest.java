package me.whereareiam.socialismus.module.chirper.common.condition;

import me.whereareiam.socialismus.event.chat.ChatDeliveredEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerRemovedEvent;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MessagesConditionTest {
	private final SocialismusPlayer alice = player();
	private final SocialismusPlayer bob = player();
	private final SocialismusPlayer carol = player();

	private final ReadMessages messages = new ReadMessages();
	private final MessagesCondition condition = new MessagesCondition(messages);

	@Test
	void holdsForThePlayersWhoReadEnough() {
		write(alice, alice, bob);
		assertFalse(holds(bob, 2));

		write(bob, alice, bob);

		assertTrue(holds(alice, 2));
		assertTrue(holds(bob, 2));
		assertFalse(holds(carol, 2));
	}

	@Test
	void aMessageNobodyElseReadDoesNotCount() {
		write(alice, alice);

		assertFalse(holds(alice, 1));
	}

	@Test
	void countsAnewAfterAnAnnouncementAndAfterLeaving() {
		write(alice, alice, bob, carol);

		messages.announced(List.of(alice));
		messages.onLeft(new SocialismusPlayerRemovedEvent(bob));

		assertFalse(holds(alice, 1));
		assertFalse(holds(bob, 1));
		assertTrue(holds(carol, 1));
	}

	@Test
	void refusesACountThatAlwaysHolds() {
		assertThrows(IllegalArgumentException.class, () -> new MessagesCondition.Settings(0));
	}

	private boolean holds(SocialismusPlayer player, int count) {
		return condition.holds(player, new MessagesCondition.Settings(count)).passed();
	}

	private void write(SocialismusPlayer writer, SocialismusPlayer... readers) {
		messages.onDelivered(new ChatDeliveredEvent(FormattedChatMessage.builder()
				.sender(writer)
				.recipients(List.of(readers))
				.build()));
	}

	private static SocialismusPlayer player() {
		SocialismusPlayer player = mock(SocialismusPlayer.class);
		when(player.getUniqueId()).thenReturn(UUID.randomUUID());

		return player;
	}
}
