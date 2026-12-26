package me.whereareiam.socialismus.common.chat;

import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.common.event.EventController;
import me.whereareiam.socialismus.event.chat.ChatReceivedEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerRemovedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.chat.focus.FocusTarget;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DefaultChatFocusTest {
	private final PlayerRegistry players = mock(PlayerRegistry.class);
	private final EventController events = new EventController();
	private final DefaultChatFocus focus = new DefaultChatFocus(players, events);
	private final SocialismusPlayer alice = mock(SocialismusPlayer.class);
	private final FocusTarget bob = target("dialogue");
	private final FocusTarget raid = target("roomster");

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));
		UUID id = UUID.randomUUID();
		when(alice.getUniqueId()).thenReturn(id);
		when(players.getPlayerData(id)).thenReturn(Optional.of(alice));
	}

	@Test
	void whatIsWrittenGoesToTheTargetAndOutOfChat() {
		focus.enter(alice, bob);

		ChatReceivedEvent event = writes(null);

		assertTrue(event.isCancelled());
		verify(bob).take(event.getChatMessage());
	}

	@Test
	void aTargetMayLetTheMessageGoOnInChat() {
		when(raid.take(any())).thenReturn(true);
		focus.enter(alice, raid);

		assertFalse(writes(null).isCancelled());
	}

	@Test
	void aMessageThatNamesItsChatGoesThere() {
		focus.enter(alice, bob);

		assertFalse(writes(InternalChat.builder().id("rooms").build()).isCancelled());
		verify(bob, never()).take(any());
	}

	@Test
	void whatAFailingTargetTookReachesNobody() {
		when(bob.take(any())).thenThrow(new IllegalStateException("broken"));
		focus.enter(alice, bob);

		assertTrue(writes(null).isCancelled());
	}

	@Test
	void aNewTargetReplacesTheOldAndThePlayerIsToldBoth() {
		focus.enter(alice, bob);
		focus.enter(alice, raid);

		assertEquals(Optional.of(raid), focus.current(alice));
		InOrder told = inOrder(alice);
		told.verify(alice).send(bob.entered());
		told.verify(alice).send(bob.left());
		told.verify(alice).send(raid.entered());
	}

	@Test
	void whoLeavesWritesInTheChatsAgain() {
		focus.enter(alice, bob);
		focus.leave(alice);
		focus.leave(alice);

		assertFalse(writes(null).isCancelled());
		verify(alice).send(bob.left());
	}

	@Test
	void aStoppedModuleTakesOnlyItsOwnTargetsAway() {
		focus.enter(alice, raid);

		focus.close("dialogue");
		assertEquals(Optional.of(raid), focus.current(alice));

		focus.close("roomster");
		assertTrue(focus.current(alice).isEmpty());
		verify(alice).send(raid.left());
	}

	@Test
	void whoLeavesTheServerComesBackToTheChats() {
		focus.enter(alice, bob);

		focus.onPlayerRemoved(new SocialismusPlayerRemovedEvent(alice));

		assertTrue(focus.current(alice).isEmpty());
		verify(alice, never()).send(bob.left());
	}

	private ChatReceivedEvent writes(InternalChat chat) {
		ChatReceivedEvent event = new ChatReceivedEvent(ChatMessage.builder()
				.sender(alice)
				.content(Component.text("!hi"))
				.chat(chat)
				.build());
		events.call(event);

		return event;
	}

	private static FocusTarget target(String module) {
		FocusTarget target = mock(FocusTarget.class);
		Message entered = mock(Message.class);
		Message left = mock(Message.class);
		when(target.module()).thenReturn(module);
		when(target.entered()).thenReturn(entered);
		when(target.left()).thenReturn(left);

		return target;
	}
}
