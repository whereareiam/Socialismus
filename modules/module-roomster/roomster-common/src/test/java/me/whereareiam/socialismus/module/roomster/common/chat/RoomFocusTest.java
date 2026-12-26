package me.whereareiam.socialismus.module.roomster.common.chat;

import me.whereareiam.socialismus.event.chat.ChatReceivedEvent;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomActions;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomReference;
import me.whereareiam.socialismus.module.roomster.common.TestRoomster;
import me.whereareiam.socialismus.store.Stores;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Optional;

import static me.whereareiam.socialismus.module.roomster.common.TestRoomster.shown;
import static me.whereareiam.socialismus.module.roomster.common.TestRoomster.told;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class RoomFocusTest {
	@TempDir
	Path folder;
	private TestRoomster roomster;
	private RoomActions actions;
	private SocialismusPlayer alice;
	private SocialismusPlayer bob;

	@BeforeEach
	void setUp() {
		roomster = new TestRoomster(folder);
		actions = roomster.get(RoomActions.class);
		alice = roomster.player("Alice");
		bob = roomster.player("Bob");
		when(roomster.chats().getChat("rooms")).thenReturn(Optional.of(InternalChat.builder().id("rooms").build()));
		roomster.get(RoomsChat.class).add();
	}

	@Test
	void chatGoesIntoTheRoomUntilThePlayerSwitchesBack() {
		Room raid = roomster.room("raid", alice);

		actions.switchChat(alice);
		assertTrue(told(alice).contains("You now write to the room raid in chat; /g again to stop."), told(alice));
		ChatMessage message = written("!ready?");
		assertEquals("rooms", message.getChat().getId());
		assertEquals(raid.getId(), message.getAttribute(RoomReference.ATTRIBUTE).orElseThrow().room());

		actions.switchChat(alice);
		assertTrue(told(alice).contains("You no longer write to the room raid in chat."), told(alice));
		assertNull(written("hi all").getChat());
	}

	@Test
	void whoIsInNoRoomIsTold() {
		actions.switchChat(bob);

		assertTrue(told(bob).contains("You are in no room."), told(bob));
	}

	@Test
	void choosingAnotherRoomLeavesTheSwitchUntilItIsUsedAgain() {
		Room raid = roomster.room("raid", alice);
		Room market = roomster.room("market", alice);
		actions.use(alice, "raid");
		actions.switchChat(alice);

		actions.use(alice, "market");
		assertEquals(raid.getId(), written("one").getAttribute(RoomReference.ATTRIBUTE).orElseThrow().room());

		actions.switchChat(alice);
		assertEquals(market.getId(), written("two").getAttribute(RoomReference.ATTRIBUTE).orElseThrow().room());
	}

	@Test
	void whoIsRemovedFromTheRoomWritesInTheChatsAgain() {
		roomster.get(RoomFocus.class).watch(roomster.get(Stores.class));
		Room raid = roomster.room("raid", alice, bob);
		actions.switchChat(bob);

		roomster.get(Rooms.class).leave(raid, bob.getUniqueId());

		assertTrue(told(bob).contains("You no longer write to the room raid in chat."), told(bob));
		assertFalse(roomster.chats(bob, "hi").isCancelled());
	}

	@Test
	void whatWasMeantForALostRoomReachesNobody() {
		Room raid = roomster.room("raid", alice);
		actions.switchChat(alice);
		roomster.get(Rooms.class).delete(raid);

		assertTrue(roomster.chats(alice, "secret").isCancelled());
		assertTrue(shown(alice).getLast().contains("You no longer write to the room raid in chat."), told(alice));
	}

	private ChatMessage written(String text) {
		ChatReceivedEvent event = roomster.chats(alice, text);
		assertFalse(event.isCancelled());

		return event.getChatMessage();
	}
}
