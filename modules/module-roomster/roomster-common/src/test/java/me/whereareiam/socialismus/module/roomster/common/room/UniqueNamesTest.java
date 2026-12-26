package me.whereareiam.socialismus.module.roomster.common.room;

import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.common.RoomsterStores;
import me.whereareiam.socialismus.module.roomster.common.TestRoomster;
import me.whereareiam.socialismus.store.Stores;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UniqueNamesTest {
	@TempDir
	Path folder;

	@Test
	void theLaterOfTwoRoomsOfOneNameIsRenamed() {
		TestRoomster roomster = new TestRoomster(folder);
		roomster.get(UniqueNames.class).watch();
		Room first = roomster.room("raid", roomster.player("Alice"));
		// Another server made this one before it knew of the first.
		Room second = first.withId(UUID.randomUUID()).withCreated(first.getCreated().plusMillis(5));

		roomster.get(Stores.class).of(RoomsterStores.ROOMS).put(second.getId(), second);

		Rooms rooms = roomster.get(Rooms.class);
		assertEquals("raid", rooms.find(first.getId()).orElseThrow().getName());
		assertEquals("raid-" + second.getId().toString().substring(0, 4), rooms.find(second.getId()).orElseThrow().getName());
	}
}
