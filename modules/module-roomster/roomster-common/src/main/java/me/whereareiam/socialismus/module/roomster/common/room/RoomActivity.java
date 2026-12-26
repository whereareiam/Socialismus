package me.whereareiam.socialismus.module.roomster.common.room;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.common.RoomsterStores;
import me.whereareiam.socialismus.module.roomster.common.news.Newsroom;
import me.whereareiam.socialismus.module.roomster.common.news.RoomNews;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Remembers when someone last wrote in each room, and deletes the rooms nobody wrote in for as long as
 * {@code unused.after} says.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RoomActivity {
	// Written with every message otherwise, on every server and in the database.
	private static final Duration PRECISION = Duration.ofHours(1);

	private final Stores stores;
	private final Rooms rooms;
	private final Newsroom newsroom;
	private final Provider<RoomsterSettings> settings;
	private final Clock clock;

	/**
	 * Remembers that someone writes in a room now.
	 *
	 * @param room the room's id
	 */
	public void touch(@NotNull UUID room) {
		Store<UUID, Instant> activity = stores.of(RoomsterStores.ACTIVITY);
		Instant now = clock.instant();
		boolean recent = activity.get(room).filter(last -> last.plus(PRECISION).isAfter(now)).isPresent();
		if (!recent) activity.put(room, now);
	}

	/**
	 * Deletes the unused rooms, when {@code unused.delete} is on, and tells their members.
	 */
	public void deleteUnused() {
		RoomsterSettings.Unused unused = settings.get().getUnused();
		if (!unused.isDelete()) return;

		Instant limit = clock.instant().minus(unused.getAfter());
		for (Room room : rooms.all()) {
			if (lastUsed(room).isAfter(limit)) continue;

			RoomNews news = RoomNews.of(RoomNews.Kind.UNUSED, room, rooms.members(room));
			if (rooms.delete(room)) newsroom.publish(news);
		}
	}

	private Instant lastUsed(Room room) {
		return stores.of(RoomsterStores.ACTIVITY).get(room.getId()).orElse(room.getCreated());
	}
}
