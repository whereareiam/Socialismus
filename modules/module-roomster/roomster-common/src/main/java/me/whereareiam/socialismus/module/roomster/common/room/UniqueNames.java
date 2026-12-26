package me.whereareiam.socialismus.module.roomster.common.room;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.common.RoomsterStores;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.UUID;

/**
 * Keeps the names of the rooms unique where the servers of a network cannot ask each other first: when two of them make
 * a room of the same name at the same moment, the later one gets a part of its id behind its name. Every server comes
 * to the same name, so it does not matter which of them does it.
 */
@Singleton
public class UniqueNames {
	private static final int SUFFIX = 4;

	private final Store<UUID, Room> rooms;
	private volatile boolean watching;

	@Inject
	public UniqueNames(@NotNull Stores stores) {
		this.rooms = stores.of(RoomsterStores.ROOMS);
	}

	/**
	 * Watches the rooms from now on.
	 */
	public void watch() {
		watching = true;
		rooms.onChange((id, previous, current) -> {
			if (watching && current != null && (previous == null || !previous.getName().equals(current.getName()))) settle(current);
		});
	}

	/**
	 * Watches them no longer.
	 */
	public void close() {
		watching = false;
	}

	private void settle(Room changed) {
		rooms.entries().values().stream()
				.filter(room -> room.getName().equalsIgnoreCase(changed.getName()))
				.sorted(Comparator.comparing(Room::getCreated).thenComparing(Room::getId))
				.skip(1)
				.forEach(later -> rooms.put(later.getId(), later.withName(later.getName() + "-" + later.getId().toString().substring(0, SUFFIX))));
	}
}
