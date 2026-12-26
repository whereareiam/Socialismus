package me.whereareiam.socialismus.module.roomster.common.access;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.common.condition.RoomsterConditions;
import me.whereareiam.socialismus.module.roomster.common.room.Capacity;
import me.whereareiam.socialismus.module.roomster.common.room.RoomDirectory;

/**
 * Whether a player may have one more room, telling them when not.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class RoomLimits {
	private final RoomDirectory directory;
	private final RoomsterConditions conditions;
	private final Capacity capacity;
	private final RoomsterMessages messages;

	/**
	 * Checks whether a player may own one more room, and so be in one more.
	 *
	 * @param player the player, who is told when they may not
	 * @return whether they may
	 */
	public boolean mayOwn(SocialismusPlayer player) {
		int limit = conditions.limit(player).getOwned();
		long owned = directory.of(player.getUniqueId()).stream()
				.filter(room -> room.getOwner().equals(player.getUniqueId()))
				.count();
		if (reached(limit, owned)) {
			player.send(messages.rooms().ownsTooMany(limit));
			return false;
		}

		return mayJoin(player);
	}

	/**
	 * Checks whether a player may be in one more room.
	 *
	 * @param player the player, who is told when they may not
	 * @return whether they may
	 */
	public boolean mayJoin(SocialismusPlayer player) {
		int limit = conditions.limit(player).getJoined();
		if (!reached(limit, directory.of(player.getUniqueId()).size())) return true;

		player.send(messages.entry().inTooMany(limit));

		return false;
	}

	/**
	 * Tells whether a room has no place for another member.
	 *
	 * @param room the room
	 * @return whether it is full
	 */
	public boolean isFull(Room room) {
		return reached(capacity.refreshed(room).getCapacity(), directory.members(room.getId()).size());
	}

	private static boolean reached(int limit, long count) {
		return limit != Room.UNLIMITED && count >= limit;
	}
}
