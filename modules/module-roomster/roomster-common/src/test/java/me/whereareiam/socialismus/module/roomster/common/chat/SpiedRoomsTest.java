package me.whereareiam.socialismus.module.roomster.common.chat;

import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.chat.ChatParameters;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.event.RoomCreatedEvent;
import me.whereareiam.socialismus.module.roomster.api.event.RoomJoinedEvent;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.common.TestRoomster;
import me.whereareiam.socialismus.module.roomster.common.config.RoomsChatConfig;
import me.whereareiam.socialismus.service.spy.SpySettings;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class SpiedRoomsTest {
	@TempDir
	Path folder;

	private TestRoomster roomster;
	private SpiedRooms spied;

	@BeforeEach
	void setUp() {
		roomster = new TestRoomster(folder);
		spied = roomster.get(SpiedRooms.class);
	}

	@Test
	void staffCanWatchEachRoomAlone() {
		roomster.room("raid", roomster.player("Alice"));

		assertEquals(List.of("raid"), List.copyOf(spied.details()));
		assertTrue(spied.knows("RAID"));
		assertFalse(spied.knows("guild"));
	}

	@Test
	void whoMakesOrJoinsARoomIsToldEveryTime() {
		SocialismusPlayer alice = roomster.player("Alice");
		SocialismusPlayer bob = roomster.player("Bob");
		Room room = roomster.room("raid", alice, bob);

		spied.onCreated(new RoomCreatedEvent(room));
		spied.onJoined(new RoomJoinedEvent(room, roomster.get(Rooms.class).member(room.getId(), bob.getUniqueId()).orElseThrow()));

		verify(roomster.spying()).notify(eq("rooms"), eq(alice), any(Message.class));
		verify(roomster.spying()).notify(eq("rooms"), eq(bob), any(Message.class));
		assertEquals(SpySettings.Repeat.ALWAYS, spied.settings().getNotice().getRepeat());
	}

	@Test
	void nobodyIsToldWhereTheRoomsChatKeepsStaffOut() {
		SocialismusPlayer alice = roomster.player("Alice");
		Room room = roomster.room("raid", alice);
		RoomsChatConfig chat = roomster.get(RoomsChatConfig.class);
		chat.setChat(chat.getChat().toBuilder().parameters(ChatParameters.builder().spyable(false).build()).build());

		spied.onCreated(new RoomCreatedEvent(room));

		verifyNoInteractions(roomster.spying());
	}
}
