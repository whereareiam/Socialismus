package me.whereareiam.socialismus.integration.statistics.metric;

import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.chat.ChatBroadcastEvent;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChatActivityTest {
	private final ChatActivity activity = new ChatActivity(mock(EventManager.class));

	@Test
	void countsTheMessagesOfPlayersHere() {
		activity.onBroadcast(message(true, false));
		activity.onBroadcast(message(true, false));

		assertEquals(2, activity.getMessages().total());
	}

	@Test
	void leavesOutRelayedAndCancelledMessages() {
		activity.onBroadcast(message(false, false));
		activity.onBroadcast(message(true, true));

		assertEquals(0, activity.getMessages().total());
	}

	private static ChatBroadcastEvent message(boolean here, boolean cancelled) {
		SocialismusPlayer sender = mock(SocialismusPlayer.class);
		when(sender.isHostedHere()).thenReturn(here);

		return new ChatBroadcastEvent(FormattedChatMessage.builder().sender(sender).build(), cancelled);
	}
}
