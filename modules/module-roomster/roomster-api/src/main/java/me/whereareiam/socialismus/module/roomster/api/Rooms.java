package me.whereareiam.socialismus.module.roomster.api;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The chat rooms and who is in them, on this server or, with SocialismusNetwork, on every server. It changes rooms as
 * it is told, without asking what a player may do or telling anyone; {@link RoomActions} does that.
 *
 * <pre>{@code
 * Room room = rooms.create("friday-raid", RoomVisibility.PRIVATE, alice).orElseThrow();
 * rooms.join(room, bob);
 * rooms.assign(room, bob.getUniqueId(), "moderator");
 * }</pre>
 */
public interface Rooms {
	/**
	 * Finds a room by its id.
	 *
	 * @param id the room's id
	 * @return the room, empty when there is none
	 */
	@NotNull Optional<Room> find(@NotNull UUID id);

	/**
	 * Finds a room by its name, ignoring case.
	 *
	 * @param name the room's name
	 * @return the room, empty when there is none
	 */
	@NotNull Optional<Room> find(@NotNull String name);

	/**
	 * Returns every room.
	 *
	 * @return the rooms, by name
	 */
	@NotNull List<Room> all();

	/**
	 * Returns the rooms a player is in.
	 *
	 * @param player the player's unique id
	 * @return the rooms, the one joined last first
	 */
	@NotNull List<Room> of(@NotNull UUID player);

	/**
	 * Returns the members of a room.
	 *
	 * @param room the room
	 * @return the members, the highest role first and within a role the longest-serving first
	 */
	@NotNull List<RoomMember> members(@NotNull Room room);

	/**
	 * Finds a member of a room.
	 *
	 * @param room   the room's id
	 * @param player the player's unique id
	 * @return the member, empty when the room is gone or the player is not in it
	 */
	@NotNull Optional<RoomMember> member(@NotNull UUID room, @NotNull UUID player);

	/**
	 * Makes a room that belongs to a player, its first member.
	 *
	 * @param name       the room's name
	 * @param visibility who finds it
	 * @param owner      the player it belongs to
	 * @return the room, empty when the name is taken
	 */
	@NotNull Optional<Room> create(@NotNull String name, @NotNull RoomVisibility visibility, @NotNull SocialismusPlayer owner);

	/**
	 * Renames a room.
	 *
	 * @param room the room
	 * @param name its new name
	 * @return whether it was renamed; {@code false} when the name is taken or the room is gone
	 */
	boolean rename(@NotNull Room room, @NotNull String name);

	/**
	 * Changes who finds a room.
	 *
	 * @param room       the room
	 * @param visibility who finds it from now on
	 * @return whether it was changed; {@code false} when the room is gone
	 */
	boolean show(@NotNull Room room, @NotNull RoomVisibility visibility);

	/**
	 * Hands a room over to another member. The owner before gets the highest role below the owner's.
	 *
	 * @param room   the room
	 * @param player the unique id of the member it belongs to from now on
	 * @return whether it was handed over; {@code false} when the player is not in the room or owns it already
	 */
	boolean transfer(@NotNull Room room, @NotNull UUID player);

	/**
	 * Deletes a room with its members, invites and bans.
	 *
	 * @param room the room
	 * @return whether it was deleted; {@code false} when it was gone already
	 */
	boolean delete(@NotNull Room room);

	/**
	 * Adds a player to a room with the role new members get. It lets them in whatever the room's capacity and bans say.
	 *
	 * @param room   the room
	 * @param player the player
	 * @return whether they joined; {@code false} when the room is gone or they are in it already
	 */
	boolean join(@NotNull Room room, @NotNull SocialismusPlayer player);

	/**
	 * Takes a member out of a room. An owner who goes hands it to the longest-serving member of the highest role, and
	 * a room its last member leaves is deleted.
	 *
	 * @param room   the room
	 * @param player the member's unique id
	 * @return whether they left; {@code false} when they were not in it
	 */
	boolean leave(@NotNull Room room, @NotNull UUID player);

	/**
	 * Gives a member another role. The owner's role is given by {@link #transfer} alone.
	 *
	 * @param room   the room
	 * @param player the member's unique id
	 * @param role   the role's id
	 * @return whether they got it; {@code false} when nobody defines the role, it is the owner's, or the player owns the room or is not in it
	 */
	boolean assign(@NotNull Room room, @NotNull UUID player, @NotNull String role);
}
