package me.whereareiam.socialismus.module.roomster.api;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * What players do with rooms, as the commands offer it: each action checks what the player may do, does it, and tells
 * them and the members it concerns. A room a player may not know of is unknown to them.
 *
 * <p>Where a room is {@code null}, the action is about the player's current room: the one they chose, or else the one
 * they joined last.
 */
public interface RoomActions {
	/**
	 * Makes a room that belongs to the player and becomes their current one.
	 *
	 * @param player     the player
	 * @param name       the room's name
	 * @param visibility who finds it
	 */
	void create(@NotNull SocialismusPlayer player, @NotNull String name, @NotNull RoomVisibility visibility);

	/**
	 * Invites a player to a room.
	 *
	 * @param player the player who invites
	 * @param target the name of the invited player, who may be on another server
	 * @param room   the room's name
	 */
	void invite(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room);

	/**
	 * Joins a public room or one the player is invited to, which becomes their current one.
	 *
	 * @param player the player
	 * @param room   the room's name
	 */
	void join(@NotNull SocialismusPlayer player, @NotNull String room);

	/**
	 * Declines an invite.
	 *
	 * @param player the invited player
	 * @param room   the room's name
	 */
	void decline(@NotNull SocialismusPlayer player, @NotNull String room);

	/**
	 * Leaves a room.
	 *
	 * @param player the player
	 * @param room   the room's name
	 */
	void leave(@NotNull SocialismusPlayer player, @Nullable String room);

	/**
	 * Chooses the player's current room.
	 *
	 * @param player the player
	 * @param room   the room's name
	 */
	void use(@NotNull SocialismusPlayer player, @NotNull String room);

	/**
	 * Shows the player their rooms, the public ones and their invites.
	 *
	 * @param player the player
	 */
	void list(@NotNull SocialismusPlayer player);

	/**
	 * Shows the player who is in a room.
	 *
	 * @param player the player
	 * @param room   the room's name
	 */
	void members(@NotNull SocialismusPlayer player, @Nullable String room);

	/**
	 * Hides the messages of a room from the player, or shows them again.
	 *
	 * @param player the player
	 * @param room   the room's name
	 */
	void mute(@NotNull SocialismusPlayer player, @Nullable String room);

	/**
	 * Turns invites off for the player, or on again.
	 *
	 * @param player the player
	 */
	void toggleInvites(@NotNull SocialismusPlayer player);

	/**
	 * Removes a member from a room.
	 *
	 * @param player the player who removes them
	 * @param target the member's name
	 * @param room   the room's name
	 */
	void kick(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room);

	/**
	 * Keeps a player out of a room, removing them when they are in it.
	 *
	 * @param player the player who bans them
	 * @param target the name of a member or an online player
	 * @param room   the room's name
	 */
	void ban(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room);

	/**
	 * Lets a banned player join a room again.
	 *
	 * @param player the player who lets them
	 * @param target the banned player's name
	 * @param room   the room's name
	 */
	void unban(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room);

	/**
	 * Gives a member a role.
	 *
	 * @param player the player who gives it
	 * @param target the member's name
	 * @param role   the role's id
	 * @param room   the room's name
	 */
	void role(@NotNull SocialismusPlayer player, @NotNull String target, @NotNull String role, @Nullable String room);

	/**
	 * Gives a member the next higher role.
	 *
	 * @param player the player who gives it
	 * @param target the member's name
	 * @param room   the room's name
	 */
	void promote(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room);

	/**
	 * Gives a member the next lower role.
	 *
	 * @param player the player who gives it
	 * @param target the member's name
	 * @param room   the room's name
	 */
	void demote(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room);

	/**
	 * Renames a room.
	 *
	 * @param player the player
	 * @param name   the new name
	 * @param room   the room's name until now
	 */
	void rename(@NotNull SocialismusPlayer player, @NotNull String name, @Nullable String room);

	/**
	 * Changes who finds a room.
	 *
	 * @param player     the player
	 * @param visibility who finds it from now on
	 * @param room       the room's name
	 */
	void show(@NotNull SocialismusPlayer player, @NotNull RoomVisibility visibility, @Nullable String room);

	/**
	 * Hands a room the player owns over to another member.
	 *
	 * @param player the player
	 * @param target the member's name
	 * @param room   the room's name
	 */
	void transfer(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room);

	/**
	 * Deletes a room.
	 *
	 * @param player the player
	 * @param room   the room's name
	 */
	void delete(@NotNull SocialismusPlayer player, @NotNull String room);

	/**
	 * Writes into the player's current room.
	 *
	 * @param player the player
	 * @param text   what they write
	 */
	void write(@NotNull SocialismusPlayer player, @NotNull String text);

	/**
	 * Switches what the player writes in chat into their current room, or back.
	 *
	 * @param player the player
	 */
	void switchChat(@NotNull SocialismusPlayer player);
}
