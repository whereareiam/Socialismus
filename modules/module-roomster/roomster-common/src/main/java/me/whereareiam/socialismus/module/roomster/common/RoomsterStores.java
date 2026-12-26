package me.whereareiam.socialismus.module.roomster.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.common.member.RoomBan;
import me.whereareiam.socialismus.module.roomster.common.member.RoomInvite;
import me.whereareiam.socialismus.module.roomster.common.member.RoomPreferences;
import me.whereareiam.socialismus.store.StoreKey;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.UUID;

/**
 * The stores Roomster keeps its state in. Replicated ones are shared by every server with SocialismusNetwork, and
 * persistent ones survive restarts with SocialismusDatabase; without them each stays in this server's memory. Every
 * member has an entry of their own, so a player who joins on one server and one who is removed on another at the same
 * moment do not undo each other.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RoomsterStores {
	/**
	 * The rooms by their id.
	 */
	public static final StoreKey<UUID, Room> ROOMS = StoreKey.of("roomster:rooms", UUID.class, Room.class)
			.replicated()
			.persistent();

	/**
	 * The members of the rooms, by {@link #key room/player}.
	 */
	public static final StoreKey<String, RoomMember> MEMBERS = StoreKey.of("roomster:members", String.class, RoomMember.class)
			.replicated()
			.persistent();

	/**
	 * The players banned from a room, by {@link #key room/player}.
	 */
	public static final StoreKey<String, RoomBan> BANS = StoreKey.of("roomster:bans", String.class, RoomBan.class)
			.replicated()
			.persistent();

	/**
	 * The invites that still hold, by {@link #key room/player}, forgotten after {@code invites.expiry}.
	 */
	public static final StoreKey<String, RoomInvite> INVITES = StoreKey.of("roomster:invites", String.class, RoomInvite.class)
			.replicated();

	/**
	 * What each player chose for themselves.
	 */
	public static final StoreKey<UUID, RoomPreferences> PREFERENCES = StoreKey.of("roomster:preferences", UUID.class, RoomPreferences.class)
			.replicated()
			.persistent();

	/**
	 * When someone last wrote in each room, kept to the hour.
	 */
	public static final StoreKey<UUID, Instant> ACTIVITY = StoreKey.of("roomster:activity", UUID.class, Instant.class)
			.replicated()
			.persistent();

	/**
	 * The key of what is kept about one player in one room.
	 *
	 * @param room   the room's id
	 * @param player the player's unique id
	 * @return the key
	 */
	public static @NotNull String key(@NotNull UUID room, @NotNull UUID player) {
		return room + "/" + player;
	}
}
