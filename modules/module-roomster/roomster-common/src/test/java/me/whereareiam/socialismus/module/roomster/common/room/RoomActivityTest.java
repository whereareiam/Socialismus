package me.whereareiam.socialismus.module.roomster.common.room;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.common.RoomsterStores;
import me.whereareiam.socialismus.module.roomster.common.TestRoomster;
import me.whereareiam.socialismus.store.Stores;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static me.whereareiam.socialismus.module.roomster.common.TestRoomster.told;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomActivityTest {
	@TempDir
	Path folder;

	@Test
	void roomsNobodyWroteInAreDeletedWhenAnAdminWantsIt() {
		TestRoomster roomster = new TestRoomster(folder);
		SocialismusPlayer alice = roomster.player("Alice");
		Room unused = roomster.room("old", alice);
		Room used = roomster.room("used", alice);
		Instant longAgo = Instant.now().minus(Duration.ofDays(40));
		for (Room room : List.of(unused, used))
			roomster.get(Stores.class).of(RoomsterStores.ROOMS).put(room.getId(), room.withCreated(longAgo));
		RoomActivity activity = roomster.get(RoomActivity.class);
		activity.touch(used.getId());

		activity.deleteUnused();
		assertEquals(2, roomster.get(Rooms.class).all().size());

		roomster.get(RoomsterSettings.class).getUnused().setDelete(true);
		activity.deleteUnused();

		assertEquals(List.of("used"), roomster.get(Rooms.class).all().stream().map(Room::getName).toList());
		assertTrue(told(alice).contains("old"), told(alice));
	}
}
