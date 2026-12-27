package me.whereareiam.socialismus.module.dialogue.common.moderation;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.event.DialogueDeliveredEvent;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.common.DialogueNotices;
import me.whereareiam.socialismus.module.dialogue.common.TestDataBuilder;
import me.whereareiam.socialismus.module.dialogue.common.delivery.MessageRenderer;
import me.whereareiam.socialismus.service.spy.Spying;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MessageSpyingTest {
	private final Spying spying = mock(Spying.class);
	private final MessageRenderer renderer = mock(MessageRenderer.class);
	private final DialogueNotices notices = mock(DialogueNotices.class);
	private final MessageSpying messageSpying = new MessageSpying(spying, renderer, notices);

	private final SocialismusPlayer alice = TestDataBuilder.mockPlayer("Alice");
	private final SocialismusPlayer bob = TestDataBuilder.mockPlayer("Bob");
	private final SocialismusPlayer staff = TestDataBuilder.mockPlayer("Staff");

	@BeforeEach
	void setUp() {
		when(spying.watching("messages", List.of("Alice", "Bob"))).thenReturn(List.of(staff));
		when(spying.watching("messages", List.of("Staff", "Bob"))).thenReturn(List.of(staff));
	}

	@Test
	void staffWhoWatchSeeTheMessage() {
		Message message = TestDataBuilder.messageFrom(alice, "Bob").build();

		messageSpying.onDelivered(new DialogueDeliveredEvent(message, bob));

		verify(renderer).showSpied(message, bob, staff);
	}

	@Test
	void staffWhoTakePartSeeOnlyTheirOwnCopy() {
		messageSpying.onDelivered(new DialogueDeliveredEvent(TestDataBuilder.messageFrom(staff, "Bob").build(), bob));

		verifyNoInteractions(renderer);
	}

	@Test
	void theMessagesOfAndToAnExemptPlayerAreHidden() {
		messageSpying.onDelivered(new DialogueDeliveredEvent(TestDataBuilder.messageFrom(alice, "Bob").hiddenFromSpies(true).build(), bob));
		when(spying.hides("messages", bob)).thenReturn(true);
		messageSpying.onDelivered(new DialogueDeliveredEvent(TestDataBuilder.messageFrom(alice, "Bob").build(), bob));

		verify(renderer, never()).showSpied(any(), any(), any());
	}

	@Test
	void bothAreToldThatStaffCanRead_ASenderElsewhereByTheirOwnServer() {
		messageSpying.onDelivered(new DialogueDeliveredEvent(TestDataBuilder.messageFrom(alice, "Bob").build(), bob));
		verify(notices).readByStaff(bob);
		verify(notices, never()).readByStaff(alice);

		when(alice.isHostedHere()).thenReturn(true);
		messageSpying.onDelivered(new DialogueDeliveredEvent(TestDataBuilder.messageFrom(alice, "Bob").build(), bob));
		verify(notices).readByStaff(alice);
	}
}
