package me.whereareiam.socialismus.module.roomster.common.room;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.common.RoomsterStores;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Looks up rooms and their members. A member whose room is gone is in no room.
 */
@Singleton
public class RoomDirectory {
	private final Store<UUID, Room> rooms;
	private final Store<String, RoomMember> members;

	@Inject
	public RoomDirectory(@NotNull Stores stores) {
		this.rooms = stores.of(RoomsterStores.ROOMS);
		this.members = stores.of(RoomsterStores.MEMBERS);
	}

	/**
	 * Finds a room by its id.
	 *
	 * @param id the room's id
	 * @return the room, empty when there is none
	 */
	public @NotNull Optional<Room> find(@NotNull UUID id) {
		return rooms.get(id);
	}

	/**
	 * Finds a room by its name, ignoring case.
	 *
	 * @param name the room's name
	 * @return the room, empty when there is none
	 */
	public @NotNull Optional<Room> find(@NotNull String name) {
		return rooms.entries().values().stream().filter(room -> room.getName().equalsIgnoreCase(name)).findFirst();
	}

	/**
	 * Returns every room, by name.
	 *
	 * @return the rooms
	 */
	public @NotNull List<Room> all() {
		return rooms.entries().values().stream()
				.sorted(Comparator.comparing(Room::getName, String.CASE_INSENSITIVE_ORDER))
				.toList();
	}

	/**
	 * Returns the rooms a player is in, the one joined last first.
	 *
	 * @param player the player's unique id
	 * @return the rooms
	 */
	public @NotNull List<Room> of(@NotNull UUID player) {
		return members.entries().values().stream()
				.filter(member -> member.getPlayer().equals(player))
				.sorted(Comparator.comparing(RoomMember::getJoined).reversed())
				.flatMap(member -> find(member.getRoom()).stream())
				.toList();
	}

	/**
	 * Returns the members of a room, the longest-serving first.
	 *
	 * @param room the room's id
	 * @return the members
	 */
	public @NotNull List<RoomMember> members(@NotNull UUID room) {
		return members.entries().values().stream()
				.filter(member -> member.getRoom().equals(room))
				.sorted(Comparator.comparing(RoomMember::getJoined))
				.toList();
	}

	/**
	 * Finds a member of a room.
	 *
	 * @param room   the room's id
	 * @param player the player's unique id
	 * @return the member, empty when the room is gone or the player is not in it
	 */
	public @NotNull Optional<RoomMember> member(@NotNull UUID room, @NotNull UUID player) {
		if (rooms.get(room).isEmpty()) return Optional.empty();

		return members.get(RoomsterStores.key(room, player));
	}
}
